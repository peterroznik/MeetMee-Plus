const { setGlobalOptions } = require("firebase-functions");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();

setGlobalOptions({ maxInstances: 10 });

// 1. Trigger pre doručenie push notifikácie pri novom chate
exports.onNewMessage = onDocumentCreated("chats/{chatId}", async (event) => {
    const chatData = event.data.data();
    const receiverId = chatData.receiver_id;

    if (!receiverId) {
        console.log("No receiver_id found in chat document.");
        return;
    }

    try {
        const userDoc = await admin.firestore().collection("users").doc(receiverId).get();
        if (!userDoc.exists) {
            console.log(`User document for ID: ${receiverId} does not exist.`);
            return;
        }

        const userData = userDoc.data();
        const fcmToken = userData.firebase_token || userData.firebaseToken || userData.fcm_token || userData.token;

        if (!fcmToken) {
            console.log(`No FCM token found for user ${receiverId}.`);
            return;
        }

        const message = {
            data: {
                type: "new_message",
                title: "New Message!",
                body: chatData.chat_message || "You have a new message."
            },
            token: fcmToken
        };

        await admin.messaging().send(message);
        console.log("Chat notification sent successfully!");
    } catch (error) {
        console.error("Error in onNewMessage:", error);
    }
});

// 2. Trigger pre doručenie push notifikácie pri novej zhode (Match)
exports.onNewMatch = onDocumentCreated("matches/{matchId}", async (event) => {
    const matchData = event.data.data();
    const userId = matchData.user_id;
    const matchType = matchData.match_type; // interest alebo proximity

    if (!userId) {
        console.log("No user_id found in match document.");
        return;
    }

    try {
        const userDoc = await admin.firestore().collection("users").doc(userId).get();
        if (!userDoc.exists) {
            console.log(`User document for ID: ${userId} does not exist.`);
            return;
        }

        const userData = userDoc.data();
        const fcmToken = userData.firebase_token || userData.firebaseToken || userData.fcm_token || userData.token;

        if (!fcmToken) {
            console.log(`No FCM token found for user ${userId}.`);
            return;
        }

        const bodyText = matchType === "interest"
            ? "You share 100% of mutual interests!"
            : "A matching profile is close to you!";

        const message = {
            data: {
                type: matchType === "interest" ? "interests_match" : "nearby_match",
                title: "New Match Detected!",
                body: bodyText
            },
            token: fcmToken
        };

        await admin.messaging().send(message);
        console.log("Match notification sent successfully!");
    } catch (error) {
        console.error("Error in onNewMatch:", error);
    }
});
