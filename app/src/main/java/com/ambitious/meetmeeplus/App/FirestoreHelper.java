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

    public static Long getTimestampAsLong(DocumentSnapshot doc, String fieldName) {
        if (doc == null || !doc.contains(fieldName)) {
            return null;
        }
        Object obj = doc.get(fieldName);
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        } else if (obj instanceof com.google.firebase.Timestamp) {
            return ((com.google.firebase.Timestamp) obj).toDate().getTime();
        } else if (obj instanceof java.util.Date) {
            return ((java.util.Date) obj).getTime();
        } else if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException ignored) {}
        }
        return null;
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
                                Map<String, Long> chatTimes = new HashMap<>();

                                for (DocumentSnapshot doc : senderSnaps.getDocuments()) {
                                    String rId = doc.getString("receiver_id");
                                    Long ts = getTimestampAsLong(doc, "timestamp");
                                    if (rId != null) {
                                        partnerIds.add(rId);
                                        if (ts != null && !chatTimes.containsKey(rId)) {
                                            chatTimes.put(rId, ts);
                                        }
                                    }
                                }

                                for (DocumentSnapshot doc : receiverSnaps.getDocuments()) {
                                    String sId = doc.getString("sender_id");
                                    Long ts = getTimestampAsLong(doc, "timestamp");
                                    if (sId != null) {
                                        partnerIds.add(sId);
                                        if (ts != null) {
                                            if (!chatTimes.containsKey(sId)) {
                                                chatTimes.put(sId, ts);
                                            } else {
                                                chatTimes.put(sId, Math.max(chatTimes.get(sId), ts));
                                            }
                                        }
                                    }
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

                                                    if (chatTimes.containsKey(doc.getId())) {
                                                        user.setTimestamp(chatTimes.get(doc.getId()));
                                                    }
                                                    chatPartners.add(user);
                                                }
                                            }

                                            // 🛠️ OPRAVENÉ: Chronologické zoradenie na strane klienta [1]
                                            Collections.sort(chatPartners, (u1, u2) -> Long.compare(u2.getTimestamp(), u1.getTimestamp()));

                                            callback.onSuccess(chatPartners);
                                        })
                                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }



// --- 3. GET USER PROFILE (UPRAVENÝ NA CACHE-FIRST) ---

    public static void getUserProfile(String userId, FirestoreCallback<JSONObject> callback) {

        getDb().collection(USERS_COLLECTION)

                .document(userId)

                .get(com.google.firebase.firestore.Source.CACHE)

                .addOnSuccessListener(doc -> {

                    if (doc.exists() && doc.getData() != null) {

                        Map<String, Object> data = doc.getData();

                        data.put("user_id", doc.getId());

                        callback.onSuccess(new JSONObject(data));

                    } else {

                        fetchProfileFromServer(userId, callback);

                    }

                })

                .addOnFailureListener(e -> fetchProfileFromServer(userId, callback));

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

        long oneMinuteAgo = System.currentTimeMillis() - 60000;

        getDb().collection(USERS_COLLECTION)
                //.whereEqualTo("is_online", true) /*  docasne vypnuta kontrla na test */
                //.whereGreaterThan("last_active", oneMinuteAgo) // Iba aktívni za poslednú minútu! [1]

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
                        user.setCity(doc.getString("city"));
                        user.setUserImage(doc.getString("user_image"));


                        // KĽÚČOVÝ FIX: Načítame presný GeoPoint z databázy [1]

                        com.google.firebase.firestore.GeoPoint geoPoint = doc.getGeoPoint("public_location");

                        if (geoPoint != null) {

                            user.setLat(String.valueOf(geoPoint.getLatitude()));

                            user.setLng(String.valueOf(geoPoint.getLongitude()));

                        } else {

                            user.setLat("null");

                            user.setLng("null");

                        }


                        user.setBio(doc.getString("bio"));
                        user.setRegisterId(doc.getString("register_id"));

                        // 🛠️ PRIDAJ TIETO RIADKY PRE NAČÍTANIE AKTIVITY

                        Long lastActiveVal = getTimestampAsLong(doc, "last_active");

                        user.setLastActive(lastActiveVal != null ? lastActiveVal : 0);


                        Boolean isOnlineVal = doc.getBoolean("is_online");

                        user.setOnline(isOnlineVal != null ? isOnlineVal : false);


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
    // --- 6. SEND CHAT MESSAGE (OPRAVENÁ ČASOVÁ PEČIATKA) ---
    public static void sendChatMessage(String senderId, String receiverId, String message, FirestoreCallback<Void> callback) {
        Map<String, Object> chatMap = new HashMap<>();
        chatMap.put("sender_id", senderId);
        chatMap.put("receiver_id", receiverId);
        chatMap.put("chat_id", getChatId(senderId, receiverId));
        chatMap.put("chat_message", message); // 🌟 Toto je správne zjednotené!
        chatMap.put("type", "text");

        // 🌟 OPRAVA: Zjednotenie na serverový čas Firestore namiesto System.currentTimeMillis()
        chatMap.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());

        getDb().collection(CHATS_COLLECTION)
                .add(chatMap)
                .addOnSuccessListener(docRef -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }


    // --- 7. REALTIME CHAT LISTENER ---
    private static String getChatId(String id1, String id2) {
        return id1.compareTo(id2) < 0 ? id1 + "_" + id2 : id2 + "_" + id1;
    }

    // V FirestoreHelper.java prepíš celú metódu getRecentMatches():
    public static ListenerRegistration getRecentMatches(String userId, FirestoreCallback<List<UsersResult>> callback) {
        return getDb().collection("matches")
                .whereEqualTo("user_id", userId)
                .limit(20)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        callback.onFailure(e.getMessage());
                        return;
                    }
                    if (snapshots != null) {
                        java.util.Set<String> partnerIds = new java.util.HashSet<>();
                        Map<String, Long> matchTimes = new HashMap<>();

                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            String pId = doc.getString("partner_id");
                            Long ts = getTimestampAsLong(doc, "timestamp");

                            if (pId != null) {
                                partnerIds.add(pId);
                                if (ts != null) {
                                    matchTimes.put(pId, ts); // 🛠️ OPRAVENÉ: Zápis času do mapy
                                }
                            }
                        }

                        if (partnerIds.isEmpty()) {
                            callback.onSuccess(new ArrayList<>());
                            return;
                        }

                        getDb().collection(USERS_COLLECTION)
                                .get()
                                .addOnSuccessListener(userSnaps -> {
                                    List<UsersResult> matchedPartners = new ArrayList<>();
                                    for (DocumentSnapshot doc : userSnaps.getDocuments()) {
                                        if (partnerIds.contains(doc.getId())) {
                                            UsersResult user = new UsersResult();
                                            user.setUserId(doc.getId());
                                            user.setName(doc.getString("name"));
                                            user.setUserImage(doc.getString("user_image"));
                                            user.setCity(doc.getString("city"));

                                            if (matchTimes.containsKey(doc.getId())) {
                                                user.setTimestamp(matchTimes.get(doc.getId()));
                                            }
                                            matchedPartners.add(user);
                                        }
                                    }

                                    // 🛠️ OPRAVENÉ: Chronologické zoradenie na strane klienta [1]
                                    Collections.sort(matchedPartners, (u1, u2) -> Long.compare(u2.getTimestamp(), u1.getTimestamp()));

                                    callback.onSuccess(matchedPartners);
                                })
                                .addOnFailureListener(err -> callback.onFailure(err.getMessage()));
                    }
                });
    }



    // --- 8. CHECK MOBILE EXISTS ---
    // V FirestoreHelper.java prepíš checkMobileExists na toto:

    public static void checkMobileExists(String mobile, FirestoreCallback<Boolean> callback) {

        getDb().collection(USERS_COLLECTION)

                .whereEqualTo("mobile", mobile)

                .limit(1) // Hľadáme iba 1 zhodu [2]

                .get()

                .addOnSuccessListener(snapshots -> callback.onSuccess(!snapshots.isEmpty()))

                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));

    }


    // --- 9. CHECK USERNAME EXISTS ---
    // Prepíš aj checkUsernameExists na toto:

    public static void checkUsernameExists(String username, FirestoreCallback<Boolean> callback) {

        getDb().collection(USERS_COLLECTION)

                .whereEqualTo("username", username)

                .limit(1)

                .get()

                .addOnSuccessListener(snapshots -> callback.onSuccess(!snapshots.isEmpty()))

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
                user.setCity(doc.getString("city"));
                user.setUserImage(doc.getString("user_image"));


                // KĽÚČOVÝ FIX: Načítame presný GeoPoint z databázy [1]

                com.google.firebase.firestore.GeoPoint geoPoint = doc.getGeoPoint("public_location");

                if (geoPoint != null) {

                    user.setLat(String.valueOf(geoPoint.getLatitude()));

                    user.setLng(String.valueOf(geoPoint.getLongitude()));

                } else {

                    user.setLat("null");

                    user.setLng("null");

                }



                user.setBio(doc.getString("bio"));
                user.setRegisterId(doc.getString("register_id"));
                user.setInterests((List<String>) doc.get("interests"));


                // 🛠️ PRIDAJ TIETO RIADKY PRE NAČÍTANIE AKTIVITY

                Long lastActiveVal = getTimestampAsLong(doc, "last_active");

                user.setLastActive(lastActiveVal != null ? lastActiveVal : 0);

                Boolean isOnlineVal = doc.getBoolean("is_online");

                user.setOnline(isOnlineVal != null ? isOnlineVal : false);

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
                            Long ts = getTimestampAsLong(doc, "timestamp");
                            chat.setDatetime(ts != null ? String.valueOf(ts) : "");
                            list.add(chat);
                        }

                        // Otočíme zoznam, aby boli správy zobrazené chronologicky (od najstaršej po najnovšiu) [1]
                        Collections.reverse(list);

                        callback.onSuccess(list);
                    }
                });
        }
    private static void fetchProfileFromServer(String userId, FirestoreCallback<JSONObject> callback) {

        getDb().collection(USERS_COLLECTION)

                .document(userId)

                .get(com.google.firebase.firestore.Source.SERVER)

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

    public static void updatePrivateLocation(String userId, double lat, double lng, FirestoreCallback<Void> callback) {
        Map<String, Object> preciseLoc = new HashMap<>();
        preciseLoc.put("lat", lat);
        preciseLoc.put("lng", lng);
        preciseLoc.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());

        // Zápis výhradne do zabezpečenej podkolekcie private/location
        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .collection("private")
                .document("location")
                .set(preciseLoc)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public static void updateOnlineStatus(String userId, boolean isOnline) {
        if (userId == null || userId.isEmpty()) return;

        getDb().collection(USERS_COLLECTION)
                .document(userId)
                .update("is_online", isOnline)
                .addOnSuccessListener(aVoid -> android.util.Log.d("FirestoreHelper", "Online stav úspešne zmenený na: " + isOnline))
                .addOnFailureListener(e -> android.util.Log.e("FirestoreHelper", "Zlyhalo nastavenie online stavu: " + e.getMessage()));
    }

}
