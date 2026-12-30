package com.ambitious.meetmeeplus.Service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.ambitious.meetmeeplus.Activity.HomeActivity;
import com.ambitious.meetmeeplus.Activity.ChatActivity;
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

        // 🛠️ HLAVNÝ FIX: Ak používateľ četuje, pushku a jej zvuky úplne ignorujeme!
        if (ChatActivity.isChatActivityActive) {
            return;
        }

        String title = "";
        String body = "";
        String type = "default";

        if (remoteMessage.getData().size() > 0) {
            Map<String, String> data = remoteMessage.getData();
            type = data.get("type");
            title = data.get("title");
            body = data.get("body");
        }

        if (remoteMessage.getNotification() != null) {
            if (title == null || title.isEmpty()) title = remoteMessage.getNotification().getTitle();
            if (body == null || body.isEmpty()) body = remoteMessage.getNotification().getBody();
        }

        if (title != null && !title.isEmpty()) {
            showNotification(title, body, type);

            if (!com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "voice_enabled", "1").equals("1")) return;

            final String finalType = type;

            // 🎙️ Priamy rečový generátor spustený na pozadí pre tri hlášky
            speakDirect(finalType);
        }
    }

    // Súbor: MyFirebaseMessagingService.java -> Metóda: speakDirect()
    private void speakDirect(String type) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (tts != null) {
                executeSpeech(type);
            } else {
                // 🛠️ VYMAZAL SOM BALÍČEK PRE KOMPATIBILITU S HUAWEI:
                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {
                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                        executeSpeech(type);
                    }
                }); // 👈 KĽÚČOVÝ FIX: Uzatvorené čistou });
            }
        });
    }


    private void executeSpeech(String type) {
        if (tts == null) return;

        // 🎙️ NATÍVNY FIX: Načítame aktuálny jazyk priamo z prostriedkov aplikácie bez SharedPrefs!
        String langCode = "en";
        try {
            langCode = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();
            if (langCode == null || langCode.isEmpty()) {
                langCode = getApplicationContext().getResources().getConfiguration().locale.getLanguage();
            }
            if (langCode.contains("-")) {
                langCode = langCode.split("-")[0]; // Získa "sk" z "sk-SK"
            }
        } catch (Exception e) {
            langCode = "en";
        }
        langCode = langCode.trim().toLowerCase();

        Locale locale = getLocaleForCode(langCode);
        String textToSpeak = getEventText(langCode, type, ""); // Posielame "" pre prázdne meno u

        int result = tts.setLanguage(locale);

        // Ochrana podla SelectLanguage: ak v mobile chýba slovenský hlas, vnútime EN (Locale.US) ako default
        if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.US);
            textToSpeak = getEventText("en", type, "");
        }

        tts.speak(textToSpeak, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "FCM_TTS");

        Log.d("FCM_TTS", "=== HLAS NA POZADÍ === Typ: [" + type + "] | Jazyk: [" + langCode + "] | Text: [" + textToSpeak + "]");
    }

    private Locale getLocaleForCode(String langCode) {
        switch (langCode) {
            case "en": return Locale.US;
            case "sk": return new Locale("sk", "SK");
            case "cs": return new Locale("cs", "CZ");
            case "de": return Locale.GERMAN;
            case "es": return new Locale("es", "ES");
            case "fr": return Locale.FRENCH;
            case "it": return Locale.ITALIAN;
            case "pl": return new Locale("pl", "PL");
            case "hu": return new Locale("hu", "HU");
            case "ru": return new Locale("ru", "RU");
            case "uk": return new Locale("uk", "UA");
            default: return Locale.US;
        }
    }

    // 🎙️ Tvoj presný formát s 3 parametrami (lang, type, username)
    private String getEventText(String lang, String type, String username) {
        String u = (username == null || username.trim().isEmpty()) ?
                (lang.equals("sk") ? "niekto" : (lang.equals("cs") ? "někdo" : "someone")) : username;

        switch (lang) {
            case "sk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš zhodu na blízku!";
                    case "interests_match":
                    case "match_interests":
                        return "Máte spoločné záujmy!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Prichádzajúca požiadavka na čet! Používateľ " + u + " s tebou chce četovať, prijať alebo odmietnuť?";
                    default:
                        return "Máš nové okno na schválenie! Otvor si mobil a prečítaj ho.";
                }
            case "cs":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš shodu nablízku!";
                    case "interests_match":
                    case "match_interests":
                        return "Máte společné zájmy!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Příchozí požadavek na chat! Uživatel " + u + " s tebou chce chatovat, přijmout nebo odmítnout?";
                    default:
                        return "Máš nové okno ke schválení! Otevři si mobil a přečti si ho.";
                }
            default: // Predvolená angličtina
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "You have a match nearby!";
                    case "interests_match":
                    case "match_interests":
                        return "You share common interests!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Incoming chat request! User " + u + " wants to start chat with you, accept or dismiss?";
                    default:
                        return "You have new popup window - please open your mobile and read it";
                }
        }
    }

    private void showNotification(String title, String body, String type) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        String channelId = "meetmee_notifications_v3";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Tichý režim kanála, aby sa nebili systémové zvuky s TTS
            NotificationChannel channel = new NotificationChannel(channelId, "MeetMee Notifications", NotificationManager.IMPORTANCE_LOW);
            channel.setSound(null, null);
            channel.enableVibration(false);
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
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent);

        int notificationId = 99;
        if ("new_message".equals(type)) notificationId = 100;
        else if ("nearby_match".equals(type)) notificationId = 101;
        else if ("interests_match".equals(type)) notificationId = 102;

        manager.notify(notificationId, builder.build());
    }

    @Override
    public void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
