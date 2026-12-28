package com.ambitious.meetmeeplus.Service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.ambitious.meetmeeplus.Activity.HomeActivity;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.Map;
import java.util.Locale;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private android.speech.tts.TextToSpeech tts;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String title = "";
        String body = "";
        String type = "default";

        // 1. Skontrolujeme dáta z našich Cloud funkcií (data payload) [1.1.2]
        if (remoteMessage.getData().size() > 0) {
            Map<String, String> data = remoteMessage.getData();
            type = data.get("type");
            title = data.get("title");
            body = data.get("body");
        }

        // 2. FALLBACK: Ak sú prázdne, načítame dáta z Firebase konzoly (notification payload) [1.1.2]
        if (remoteMessage.getNotification() != null) {
            if (title == null || title.isEmpty()) title = remoteMessage.getNotification().getTitle();
            if (body == null || body.isEmpty()) body = remoteMessage.getNotification().getBody();
        }

        // 3. Bezpečne zobrazíme notifikáciu a vygenerujeme náš vlastný text pre hlas!
        if (title != null && !title.isEmpty()) {
            showNotification(title, body, type);

            // Generujeme prispôsobený text pre hlasový výstup [1.1.2]
            String ttsText = "";

            if ("incoming_chat".equals(type) || "new_message".equals(type)) {
                String isChatOn = com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "isChatOn", "0");

                if ("1".equals(isChatOn)) {
                    // Sme v aktívnom čate -> prečítame reálnu správu [1.1.2]
                    ttsText = body;
                } else {
                    // Sme mimo čatu -> ohlásime prichádzajúcu žiadosť o čet [1.1.2]
                    ttsText = "INCOMING CHAT REQUEST! User " + title + " wants to chat with you! ACCEPT or DISMISS?";
                }
            } else if ("nearby_match".equals(type)) {
                ttsText = "Nearby match detected. " + body;
            } else if ("interests_match".equals(type)) {
                ttsText = "Interests match detected. " + body;
            } else {
                // Pre akýkoľvek iný typ (alebo test z konzoly) prečítame len samotné telo správy [1.1.2]
                ttsText = body;
            }

            if (ttsText != null && !ttsText.isEmpty()) {
                // 🛠️ KĽÚČOVÝ FIX: Voláme speakText s ttsText, nie s body!
                speakText(ttsText);
            }
        }
    }


    private void speakText(String text) {

        if (!com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "voice_enabled", "1").equals("1")) return;


        // 🛠️ KĽÚČOVÝ FIX: Spustíme inicializáciu na hlavnom vlákne (UI Thread) [1.1]

        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {

            if (tts != null) {

                tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

            } else {

                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {

                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {

                        tts.setLanguage(Locale.US);

                        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

                    }

                });

            }

        });

    }


    private void showNotification(String title, String body, String type) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        String channelId = "meetmee_notifications_v3"; // Nový kanál aktivuje zablokovaný zvuk na Samsungu! [1.1.2]

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "MeetMee Notifications", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("notification_type", type);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.logo_1)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        int notificationId = 99;
        if ("new_message".equals(type)) notificationId = 100;
        else if ("nearby_match".equals(type)) notificationId = 101;
        else if ("interests_match".equals(type)) notificationId = 102;

        manager.notify(notificationId, builder.build());
    }


}
