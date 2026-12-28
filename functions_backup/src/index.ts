import { onDocumentWritten } from "firebase-functions/v2/firestore";
import { getFirestore } from "firebase-admin/firestore";
import * as admin from "firebase-admin";

admin.initializeApp();
const db = getFirestore();

// Výpočet percentuálnej zhody záujmov (rovnako ako tvoj kód v Jave)
function calculateMatchPercentage(myInterests: string[], partnerInterests: string[]): number {
  if (!myInterests || !partnerInterests || myInterests.length === 0) return 0;
  let sharedCount = 0;
  for (const interest of myInterests) {
    if (partnerInterests.includes(interest)) sharedCount++;
  }
  return (sharedCount * 100) / myInterests.length;
}

// Výpočet vzdialenosti v metroch
function getDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371e3;
  const phi1 = (lat1 * Math.PI) / 180;
  const phi2 = (lat2 * Math.PI) / 180;
  const deltaPhi = ((lat2 - lat1) * Math.PI) / 180;
  const deltaLambda = ((lon2 - lon1) * Math.PI) / 180;

  const a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2) +
            Math.cos(phi1) * Math.cos(phi2) *
            Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

  return R * c;
}

export const onLocationUpdate = onDocumentWritten("users/{userId}/private/location", async (event) => {
  const snapshot = event.data?.after;
  if (!snapshot || !snapshot.exists) return;

  const data = snapshot.data();
  if (!data) return;
  const userId = event.params.userId;
  const latitude = data.lat;
  const longitude = data.lng;

  if (typeof latitude !== "number" || typeof longitude !== "number") return;

  // 1. NAČÍTANIE MOJICH ZÁUJMOV
  const myUserDoc = await db.collection("users").doc(userId).get();
  const myInterests = myUserDoc.data()?.interests || [];

  // 2. ROZMAZANIE A ZÁPIS VEREJNEJ POLOHY
  const minRadius = 500;
  const maxRadius = 1000;
  const radius = minRadius + Math.random() * (maxRadius - minRadius);
  const angle = Math.random() * 2 * Math.PI;

  const latOffset = (radius * Math.cos(angle)) / 111111;
  const lngOffset = (radius * Math.sin(angle)) / (111111 * Math.cos(latitude * (Math.PI / 180)));

  const publicLatitude = latitude + latOffset;
  const publicLongitude = longitude + lngOffset;

  await db.collection("users").doc(userId).update({
    public_location: new admin.firestore.GeoPoint(publicLatitude, publicLongitude),
    lat: publicLatitude,
    lng: publicLongitude,
    updated_at: admin.firestore.FieldValue.serverTimestamp()
  });

  // 3. VYHĽADANIE AKTÍVNYCH POUŽÍVATEĽOV
  const activeUsers = await db.collection("users").where("is_online", "==", true).get();
  const refs = activeUsers.docs
    .filter(doc => doc.id !== userId)
    .map(doc => db.collection("users").doc(doc.id).collection("private").doc("location"));

  if (refs.length === 0) return;

  const locSnapshots = await db.getAll(...refs);
  const locMap = new Map<string, { lat: number; lng: number }>();
  locSnapshots.forEach(snap => {
    if (snap.exists) {
      const partnerId = snap.ref.parent.parent!.id;
      locMap.set(partnerId, snap.data() as { lat: number; lng: number });
    }
  });

  const fifteenMinutesAgo = Date.now() - 15 * 60 * 1000;

  for (const doc of activeUsers.docs) {
    const partnerId = doc.id;
    if (partnerId === userId) continue;

    const partnerData = doc.data();

    // A) KONTROLA ZHODY ZÁUJMOM (Globálne, bez obmedzenia vzdialenosti)
    const partnerInterests = partnerData.interests || [];
    const matchPercent = calculateMatchPercentage(myInterests, partnerInterests);

    if (matchPercent === 100) {
      const existingInterest = await db.collection("matches")
        .where("user_id", "==", userId)
        .where("partner_id", "==", partnerId)
        .where("match_type", "==", "interest")
        .where("timestamp", ">", fifteenMinutesAgo)
        .limit(1)
        .get();

      if (existingInterest.empty) {
        const batch = db.batch();
        const timestamp = Date.now();
        batch.set(db.collection("matches").doc(), { user_id: userId, partner_id: partnerId, timestamp, match_type: "interest" });
        batch.set(db.collection("matches").doc(), { user_id: partnerId, partner_id: userId, timestamp, match_type: "interest" });
        await batch.commit();
        console.log(`Globálny Match záujmov zistený medzi ${userId} a ${partnerId}!`);
      }
    }

    // B) KONTROLA BLÍZKOSTI (Iba ak sú k sebe do 200m)
    const locData = locMap.get(partnerId);
    if (locData) {
      const distanceInMeters = getDistance(latitude, longitude, locData.lat, locData.lng);

      if (distanceInMeters <= 200) {
        const existingProximity = await db.collection("matches")
          .where("user_id", "==", userId)
          .where("partner_id", "==", partnerId)
          .where("match_type", "==", "proximity")
          .where("timestamp", ">", fifteenMinutesAgo)
          .limit(1)
          .get();

        if (existingProximity.empty) {
          const batch = db.batch();
          const timestamp = Date.now();
          batch.set(db.collection("matches").doc(), { user_id: userId, partner_id: partnerId, timestamp, match_type: "proximity" });
          batch.set(db.collection("matches").doc(), { user_id: partnerId, partner_id: userId, timestamp, match_type: "proximity" });
          await batch.commit();
          console.log(`Blízke stretnutie zistené medzi ${userId} a ${partnerId}!`);
        }
      }
    }
  }
});


import { onDocumentCreated } from "firebase-functions/v2/firestore";

// Reaguje na každú novú správu pridanú do kolekcie chats
export const onNewChatMessage = onDocumentCreated("chats/{messageId}", async (event) => {
  const snapshot = event.data;
  if (!snapshot) return;

  const chatData = snapshot.data();
  const receiverId = chatData.receiver_id;
  const senderId = chatData.sender_id;
  const message = chatData.chat_message;

  // 1. Načítanie FCM tokenu prijímateľa (register_id)
  const receiverDoc = await db.collection("users").doc(receiverId).get();
  const fcmToken = receiverDoc.data()?.register_id;

  if (!fcmToken) return;

  // 2. Načítanie mena odosielateľa pre krajšiu notifikáciu
  const senderDoc = await db.collection("users").doc(senderId).get();
  const senderName = senderDoc.data()?.name || "Niekto";

  // 3. Odoslanie Push notifikácie na mobil prijímateľa
  const payload = {
    token: fcmToken,
    notification: {
      title: `Nová správa od ${senderName}`,
      body: message
    },
    data: {
      sender_id: senderId,
      type: "chat_request"
    }
  };

  await admin.messaging().send(payload);
  console.log(`Push notifikácia úspešne odoslaná pre ${receiverId}`);
});

