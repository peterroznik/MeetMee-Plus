package com.ambitious.meetmeeplus.App;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.firebase.auth.FirebaseAuth;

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

    // --- 1. SIGNUP / REGISTER USER (OPRAVENÝ CEZ FIREBASE AUTH) ---
    public static void signupUser(Map<String, Object> userData, FirestoreCallback<JSONObject> callback) {
        String email = (String) userData.get("email");
        String password = (String) userData.get("password");

        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            callback.onFailure("E-mail a heslo sú povinné pre registráciu.");
            return;
        }

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        String userId = task.getResult().getUser().getUid();

                        userData.put("user_id", userId);
                        userData.remove("password");

                        if (!userData.containsKey("entrydt")) {
                            userData.put("entrydt", String.valueOf(System.currentTimeMillis()));
                        }

                        Log.d(TAG, "Writing user document to Firestore: " + userId);

                        getDb().collection(USERS_COLLECTION)
                                .document(userId)
                                .set(userData)
                                .addOnSuccessListener(aVoid -> {
                                    try {
                                        JSONObject jsonObject = new JSONObject(userData);
                                        jsonObject.put("user_id", userId);
                                        callback.onSuccess(jsonObject);
                                    } catch (Exception e) {
                                        Log.e(TAG, "Error building JSON", e);
                                        callback.onFailure(e.getMessage());
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Firestore sync failed", e);
                                    callback.onFailure("Účet vytvorený, ale zlyhalo uloženie profilu: " + e.getMessage());
                                });
                    } else {
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Chyba registrácie.";
                        callback.onFailure(errorMsg);
                    }
                });
    }

    // --- 2. LOGIN USER (OPRAVENÝ CEZ FIREBASE AUTH) ---
    public static void loginUser(String inputEmail, String inputPassword, String fcmToken, FirestoreCallback<JSONObject> callback) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(inputEmail, inputPassword)
                .addOnSuccessListener(authResult -> {
                    String userId = authResult.getUser().getUid();

                    getDb().collection(USERS_COLLECTION).document(userId)
                            .get()
                            .addOnSuccessListener(doc -> {
                                if (doc.exists() && doc.getData() != null) {
                                    if (fcmToken != null && !fcmToken.isEmpty()) {
                                        getDb().collection(USERS_COLLECTION).document(userId).update("register_id", fcmToken);
                                    }
                                    Map<String, Object> data = doc.getData();
                                    data.put("user_id", userId);
                                    callback.onSuccess(new JSONObject(data));
                                } else {
                                    callback.onFailure("Profil v databáze neexistuje.");
                                }
                            })
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure("Nesprávny e-mail alebo heslo."));
    }

    public static void updateInterests(String userId, List<String> interests, FirestoreCallback<Void> callback) {
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .update("interests", interests)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 14. GET RECENT CHAT PARTNERS (OPRAVENÝ A OBMEDZENÝ NA 10 SPRÁV) ---
    public static void getRecentConversations(String currentUserId, FirestoreCallback<List<UsersResult>> callback) {
        getDb().collection(CHATS_COLLECTION)
                .whereEqualTo("sender_id", currentUserId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(senderSnaps -> {
                    getDb().collection(CHATS_COLLECTION)
                            .whereEqualTo("receiver_id", currentUserId)
                            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                            .limit(10)
                            .get()
                            .addOnSuccessListener(receiverSnaps -> {
                                java.util.Set<String> partnerIds = new java.util.HashSet<>();
                                for (DocumentSnapshot doc : senderSnaps.getDocuments()) {
                                    String rId = doc.getString("receiver_id");
                                    if (rId != null) partnerIds.add(rId);
                                }
                                for (DocumentSnapshot doc : receiverSnaps.getDocuments()) {
                                    String sId = doc.getString("sender_id");
                                    if (sId != null) partnerIds.add(sId);
                                }

                                if (partnerIds.isEmpty()) {
                                    callback.onSuccess(new ArrayList<>());
                                    return;
                                }

                                getDb().collection(USERS_COLLECTION)
                                        .get()
                                        .addOnSuccessListener(userSnaps -> {
                                            List<UsersResult> chatPartners = new ArrayList<>();
                                            for (DocumentSnapshot doc : userSnaps.getDocuments()) {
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

        //long fifteenMinutesAgo = System.currentTimeMillis() - (15 * 60 * 1000);


        getDb().collection(USERS_COLLECTION)
                .whereEqualTo("is_online", true)
                .get()
                .addOnSuccessListener(snapshots -> {
                    List<UsersResult> userList = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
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

                        Object ageObj = doc.get("age");

                        if (ageObj != null) {

                            try {

                                if (ageObj instanceof Number) {

                                    user.setAge(((Number) ageObj).intValue()); // Ak je v DB uložené číslo [1]

                                } else {

                                    user.setAge(Integer.parseInt(ageObj.toString().trim())); // Ak je v DB uložený text [1]

                                }

                            } catch (Exception e) {

                                user.setAge(18); // Záložná hodnota (fallback) pre prípad chyby [1]

                            }

                        }


                        user.setInterests((List<String>) doc.get("interests"));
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
        chatMap.put("chat_id", getChatId(senderId, receiverId));
        chatMap.put("chat_message", message);
        chatMap.put("type", "text");
        chatMap.put("timestamp", System.currentTimeMillis());

        getDb().collection(CHATS_COLLECTION)
                .add(chatMap)
                .addOnSuccessListener(docRef -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // --- 7. REALTIME CHAT LISTENER ---
    private static String getChatId(String id1, String id2) {
        return id1.compareTo(id2) < 0 ? id1 + "_" + id2 : id2 + "_" + id1;
    }

    public static ListenerRegistration getRecentMatches(String userId, FirestoreCallback<List<UsersResult>> callback) {
        return getDb().collection("matches")
                .whereEqualTo("user_id", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(10)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        callback.onFailure(e.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<UsersResult> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            UsersResult user = doc.toObject(UsersResult.class);

                            if (user != null) {

                                user.setUserId(doc.getId());

                            }


                            list.add(user);
                        }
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
        map.put("to_email", "729mail@gmail.com");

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
                .orderBy("username")
                .limit(limit);

        if (lastVisible != null) {
            query = query.startAfter(lastVisible);
        }

        query.get().addOnSuccessListener(snapshots -> {
            List<UsersResult> userList = new ArrayList<>();
            DocumentSnapshot newLastVisible = snapshots.isEmpty() ? null : snapshots.getDocuments().get(snapshots.size() - 1);

            for (QueryDocumentSnapshot doc : snapshots) {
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

    public static ListenerRegistration listenForChat(String senderId, String receiverId, FirestoreCallback<List<ChatResult>> callback) {
        String chatId = getChatId(senderId, receiverId);

        return getDb().collection(CHATS_COLLECTION)
                .whereEqualTo("chat_id", chatId) // Filtrujeme správy pre tento chat
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING) // Stiahneme najnovšie najprv [1]
                .limit(20) // Obmedzíme na max 20 najnovších správ [1]
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        callback.onFailure(e.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        List<ChatResult> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            ChatResult chat = new ChatResult();
                            chat.setChatId(doc.getId());
                            chat.setSenderId(doc.getString("sender_id"));
                            chat.setReceiverId(doc.getString("receiver_id"));
                            chat.setChatMessage(doc.getString("chat_message"));
                            Long ts = doc.getLong("timestamp");
                            chat.setDatetime(ts != null ? String.valueOf(ts) : "");
                            list.add(chat);
                        }

                        // Otočíme zoznam, aby boli správy zobrazené chronologicky (od najstaršej po najnovšiu) [1]
                        Collections.reverse(list);

                        callback.onSuccess(list);
                    }
                });
        }


    }
