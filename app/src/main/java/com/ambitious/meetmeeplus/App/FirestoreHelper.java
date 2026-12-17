package com.ambitious.meetmeeplus.App;

import android.app.ActivityManager;
import android.util.Log;

import com.ambitious.meetmeeplus.Result.ChatResult;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private static final String USERS_COLLECTION = "users";
    private static final String CHATS_COLLECTION = "chats";
    private static final String CONTACT_COLLECTION = "contact_us";

    public interface FirestoreCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    private static FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance();
    }

    // --- 1. SIGNUP / REGISTER USER ---
    public static void signupUser(Map<String, Object> userData, FirestoreCallback<JSONObject> callback) {
        String userId = (String) userData.get("username");
        if (userId == null || userId.isEmpty()) {
            userId = System.currentTimeMillis() + "";
            userData.put("user_id", userId);
        }
        if (!userData.containsKey("entrydt")) {
            userData.put("entrydt", String.valueOf(System.currentTimeMillis()));
        }

        final String finalUserId = userId;
        Log.d(TAG, "Writing user document: " + finalUserId);

        // Fire-and-forget background sync to Firestore so UI never blocks on network state
        getDb().collection(USERS_COLLECTION)
                .document(finalUserId)
                .set(userData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Synced to Firestore successfully"))
                .addOnFailureListener(e -> Log.e(TAG, "Firestore background sync failed", e));

        try {
            JSONObject jsonObject = new JSONObject(userData);
            jsonObject.put("user_id", finalUserId);
            callback.onSuccess(jsonObject);
        } catch (Exception e) {
            Log.e(TAG, "Error building JSON", e);
            callback.onFailure(e.getMessage());
        }
    }

    // --- 2. LOGIN USER ---
    public static void loginUser(String inputUsername, String inputPassword, String fcmToken, FirestoreCallback<JSONObject> callback) {
        getDb().collection(USERS_COLLECTION)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    DocumentSnapshot matchedUser = null;
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String uName = doc.getString("username");
                        String uMobile = doc.getString("mobile");
                        String uEmail = doc.getString("email");
                        String pass = doc.getString("password");

                        if ((inputUsername.equalsIgnoreCase(uName) || inputUsername.equalsIgnoreCase(uMobile) || inputUsername.equalsIgnoreCase(uEmail))
                                && inputPassword.equals(pass)) {
                            matchedUser = doc;
                            break;
                        }
                    }

                    if (matchedUser != null) {
                        String userId = matchedUser.getId();
                        if (fcmToken != null && !fcmToken.isEmpty()) {
                            getDb().collection(USERS_COLLECTION).document(userId).update("register_id", fcmToken);
                        }
                        Map<String, Object> data = matchedUser.getData();
                        if (data != null) {
                            data.put("user_id", userId);
                            callback.onSuccess(new JSONObject(data));
                        } else {
                            callback.onFailure("Používateľské dáta neboli nájdené.");
                        }
                    } else {
                        callback.onFailure("Nesprávne prihlasovacie meno alebo heslo.");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- UPDATE USER INTERESTS ---

    public static void updateInterests(String userId, List<String> interests, FirestoreCallback<Void> callback) {


        getDb().collection(USERS_COLLECTION)

                .document(userId)

                .update("interests", interests)

                .addOnSuccessListener(aVoid -> callback.onSuccess(null))

                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        

    }


    // --- 14. GET RECENT CHAT PARTNERS ---
    public static void getRecentConversations(String currentUserId, FirestoreCallback<List<UsersResult>> callback) {
        // Načítame správy, kde si bol odosielateľom
        getDb().collection(CHATS_COLLECTION)
                .whereEqualTo("sender_id", currentUserId)
                .get()
                .addOnSuccessListener(senderSnaps -> {
                    // Načítame správy, kde si bol príjemcom
                    getDb().collection(CHATS_COLLECTION)
                            .whereEqualTo("receiver_id", currentUserId)
                            .get()
                            .addOnSuccessListener(receiverSnaps -> {

                                java.util.Set<String> partnerIds = new java.util.HashSet<>();
                                for (com.google.firebase.firestore.DocumentSnapshot doc : senderSnaps.getDocuments()) {
                                    String rId = doc.getString("receiver_id");
                                    if (rId != null) partnerIds.add(rId);
                                }
                                for (com.google.firebase.firestore.DocumentSnapshot doc : receiverSnaps.getDocuments()) {
                                    String sId = doc.getString("sender_id");
                                    if (sId != null) partnerIds.add(sId);
                                }

                                if (partnerIds.isEmpty()) {
                                    callback.onSuccess(new ArrayList<>());
                                    return;
                                }

                                // Načítame profily četovacích partnerov
                                getDb().collection(USERS_COLLECTION)
                                        .get()
                                        .addOnSuccessListener(userSnaps -> {
                                            List<UsersResult> chatPartners = new ArrayList<>();
                                            for (com.google.firebase.firestore.DocumentSnapshot doc : userSnaps.getDocuments()) {
                                                if (partnerIds.contains(doc.getId())) {
                                                    UsersResult user = new UsersResult();
                                                    user.setUserId(doc.getId());
                                                    user.setName(doc.getString("name"));
                                                    user.setUserImage(doc.getString("user_image"));
                                                    chatPartners.add(user);
                                                }
                                            }
                                            callback.onSuccess(chatPartners);
                                        })
                                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }


    // --- 3. GET USER PROFILE ---
    public static void getUserProfile(String userId, FirestoreCallback<JSONObject> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.getData() != null) {
                        Map<String, Object> data = doc.getData();
                        data.put("user_id", doc.getId());
                        callback.onSuccess(new JSONObject(data));
                    } else {
                        callback.onFailure("Profil nebol nájdený.");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 4. UPDATE PROFILE ---
    public static void updateProfile(String userId, Map<String, Object> updates, FirestoreCallback<Void> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 5. GET USERS LIST ---
    public static void getUsersList(String currentUserId, FirestoreCallback<List<UsersResult>> callback) {
        getDb().collection(USERS_COLLECTION)
                .whereEqualTo("is_online", true) // <--- TENTO JEDEN RIADOK ODOSLE FILTRÁCIU NA MAPU! [1]

                .get()
                .addOnSuccessListener(snapshots -> {
                    List<UsersResult> userList = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        /*if (currentUserId != null && !currentUserId.isEmpty() && currentUserId.equalsIgnoreCase(doc.getId())) {
                            continue;
                        }*/
                        UsersResult user = new UsersResult();
                        user.setUserId(doc.getId());
                        user.setName(doc.getString("name"));
                        user.setUsername(doc.getString("username"));
                        user.setMobile(doc.getString("mobile"));
                        user.setEmail(doc.getString("email"));
                        user.setGender(doc.getString("gender"));
                        user.setAddress(doc.getString("address"));
                        user.setUserImage(doc.getString("user_image"));
                        user.setLat(doc.getString("lat"));
                        user.setLng(doc.getString("lng"));
                        user.setBio(doc.getString("bio"));
                        user.setRegisterId(doc.getString("register_id"));

                        userList.add(user);

                        // Vnútri cyklu pre QueryDocumentSnapshot doc doplň tento riadok:
                        user.setInterests((List<String>) doc.get("interests")); // Načíta zoznam z Firestore!

                    }
                    callback.onSuccess(userList);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 6. SEND CHAT MESSAGE ---
    public static void sendChatMessage(String senderId, String receiverId, String message, FirestoreCallback<Void> callback) {
        Map<String, Object> chatMap = new HashMap<>();
        chatMap.put("sender_id", senderId);
        chatMap.put("receiver_id", receiverId);
        chatMap.put("chat_message", message);
        chatMap.put("type", "text");
        chatMap.put("timestamp", System.currentTimeMillis());

        getDb().collection(CHATS_COLLECTION)
                .add(chatMap)
                .addOnSuccessListener(docRef -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 7. REALTIME CHAT LISTENER ---
    public static ListenerRegistration listenForChat(String senderId, String receiverId, FirestoreCallback<List<ChatResult>> callback) {
        return getDb().collection(CHATS_COLLECTION)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        callback.onFailure(e.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<ChatResult> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String sId = doc.getString("sender_id");
                            String rId = doc.getString("receiver_id");

                            if ((senderId.equals(sId) && receiverId.equals(rId)) || (senderId.equals(rId) && receiverId.equals(sId))) {
                                ChatResult chat = new ChatResult();
                                chat.setChatId(doc.getId());
                                chat.setSenderId(sId);
                                chat.setReceiverId(rId);
                                chat.setChatMessage(doc.getString("chat_message"));
                                Long ts = doc.getLong("timestamp");
                                chat.setDatetime(ts != null ? String.valueOf(ts) : "");
                                list.add(chat);
                            }
                        }

                        Collections.sort(list, (o1, o2) -> o1.getDatetime().compareTo(o2.getDatetime()));

                        callback.onSuccess(list);
                    }
                });
    }

    // --- 8. CHECK MOBILE EXISTS ---
    public static void checkMobileExists(String mobile, FirestoreCallback<Boolean> callback) {
        getDb().collection(USERS_COLLECTION)
                .get()
                .addOnSuccessListener(snapshots -> {
                    boolean exists = false;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String m = doc.getString("mobile");
                        if (m != null && m.equalsIgnoreCase(mobile)) {
                            exists = true;
                            break;
                        }
                    }
                    callback.onSuccess(exists);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 9. CHECK USERNAME EXISTS ---
    public static void checkUsernameExists(String username, FirestoreCallback<Boolean> callback) {
        getDb().collection(USERS_COLLECTION)
                .get()
                .addOnSuccessListener(snapshots -> {
                    boolean exists = false;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String u = doc.getString("username");
                        if (u != null && u.equalsIgnoreCase(username)) {
                            exists = true;
                            break;
                        }
                    }
                    callback.onSuccess(exists);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 10. CHANGE PASSWORD ---
    public static void changePassword(String userId, String oldPassword, String newPassword, FirestoreCallback<Void> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String pass = doc.getString("password");
                        if (pass != null && pass.equals(oldPassword)) {
                            getDb().collection(USERS_COLLECTION).document(userId)
                                    .update("password", newPassword)
                                    .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                        } else {
                            callback.onFailure("Staré heslo nie je správne.");
                        }
                    } else {
                        callback.onFailure("Používateľ nebol nájdený.");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 11. CONTACT US ---
    public static void contactUs(String userId, String title, String message, FirestoreCallback<Void> callback) {
        Map<String, Object> map = new HashMap<>();
        map.put("user_id", userId);
        map.put("title", title);
        map.put("message", message);
        map.put("timestamp", System.currentTimeMillis());

        getDb().collection(CONTACT_COLLECTION)
                .add(map)
                .addOnSuccessListener(ref -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 12. DELETE USER ---
    public static void deleteUser(String userId, FirestoreCallback<Void> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 13. UPDATE MEMBERSHIP ---
    public static void updateMembership(String userId, String planId, FirestoreCallback<Void> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .update("plan_id", planId)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public interface PaginatedCallback<T> {
        void onSuccess(T result, DocumentSnapshot lastDocument);
        void onFailure(String errorMessage);
    }

    public static void getUsersListPaginated(String currentUserId, DocumentSnapshot lastVisible, int limit, PaginatedCallback<List<UsersResult>> callback) {
        com.google.firebase.firestore.Query query = getDb().collection(USERS_COLLECTION)
                .whereEqualTo("is_online", true)
                .orderBy("username") // Zoradenie je potrebné pre funkčnosť kurzora
                .limit(limit);

        if (lastVisible != null) {
            query = query.startAfter(lastVisible);
        }

        query.get().addOnSuccessListener(snapshots -> {
            List<UsersResult> userList = new ArrayList<>();
            DocumentSnapshot newLastVisible = snapshots.isEmpty() ? null : snapshots.getDocuments().get(snapshots.size() - 1);

            for (QueryDocumentSnapshot doc : snapshots) {
                //if (currentUserId != null && currentUserId.equalsIgnoreCase(doc.getId())) continue;
                UsersResult user = new UsersResult();
                user.setUserId(doc.getId());
                user.setName(doc.getString("name"));
                user.setUsername(doc.getString("username"));
                user.setMobile(doc.getString("mobile"));
                user.setEmail(doc.getString("email"));
                user.setGender(doc.getString("gender"));
                user.setAddress(doc.getString("address"));
                user.setUserImage(doc.getString("user_image"));
                user.setLat(doc.getString("lat"));
                user.setLng(doc.getString("lng"));
                user.setBio(doc.getString("bio"));
                user.setRegisterId(doc.getString("register_id"));
                user.setInterests((List<String>) doc.get("interests"));
                userList.add(user);
            }
            callback.onSuccess(userList, newLastVisible);
        }).addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }


}
