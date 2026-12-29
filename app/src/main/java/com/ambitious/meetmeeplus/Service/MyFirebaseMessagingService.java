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

        // 🛠️ HLAVNÝ FIX: Ak používateľ četuje, notifikáciu aj jej zvuk úplne ignorujeme!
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
            final String finalTitle = title; // Reprezentuje meno u
            final String finalBody = body;   // Reprezentuje vzdialenosť d alebo záujmy

            // 🎙️ KĽÚČOVÝ FIX: Hovoríme iba pri troch zhodách, nová správa zostane úplne ticho!
            if ("incoming_chat".equals(finalType) || "chat_active".equals(finalType) ||
                    "nearby_match".equals(finalType) || "match_distance".equals(finalType) ||
                    "interests_match".equals(finalType) || "match_interests".equals(finalType)) {

                speakDirect(finalType, finalTitle, finalBody);
            }
        }
    }

    private void speakDirect(String type, String title, String body) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (tts != null) {
                executeSpeech(type, title, body);
            } else {
                // Spúšťame bezpečne pre obídenie nekompatibilných Huawei modulov
                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {
                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                        executeSpeech(type, title, body);
                    }
                });
            }
        });
    }

    private void executeSpeech(String type, String username, String body) {
        if (tts == null) return;

        // Načítame jazyk z pamäte
        String langCode = com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "lng", "en").trim().toLowerCase();
        Locale locale = getLocaleForCode(langCode);
        String textToSpeak = getEventText(langCode, type, username, body);

        int result = tts.setLanguage(locale);

        // Ochrana: ak v mobile chýba slovenský hlas, vnútime EN ako default
        if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.US);
            textToSpeak = getEventText("en", type, username, body);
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

    private String getEventText(String lang, String type, String username, String body) {
        String u = (username == null || username.trim().isEmpty()) ?
                (lang.equals("sk") ? "niekto" : (lang.equals("cs") ? "někdo" : "someone")) : username;

        String d = (body == null || body.trim().isEmpty()) ? "0" : body;

        switch (lang) {
            case "sk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš zhodu nablízku s používateľom " + u + ", vzdialenosť: " + d + ", pozri sa na mobil.";
                    case "interests_match":
                    case "match_interests":
                        return "Máš zhodu v záujmoch s používateľom " + u + ": záujmy: " + d + " - pozri sa na mobil.";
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
                        return "Máš shodu nablízku s uživatelem " + u + ", vzdálenost: " + d + ", podívej se na mobil.";
                    case "interests_match":
                    case "match_interests":
                        return "Máš shodu v zájmech s uživatelem " + u + ": zájmy: " + d + " - podívej se na mobil.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Příchozí požadavek na chat! Uživatel " + u + " s tebou chce chatovat, přijmout nebo odmítnout?";
                    default:
                        return "Máš nové okno ke schválení! Otevři si mobil a přečti si ho.";
                }
            case "de":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Du hast ein Match in der Nähe mit dem Benutzer " + u + ", Entfernung: " + d + ", schau auf dein Handy.";
                    case "interests_match":
                    case "match_interests":
                        return "Ein Übereinstimmung der Interessen wurde mit dem Benutzer " + u + " erkannt: Interessen: " + d + " - schau auf dein Handy.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Eingehende Chat-Anfrage! Der Benutzer " + u + " möchte mit dir chatten, annehmen oder ablehnen?";
                    default:
                        return "Du hast ein neues Genehmigungsfenster - öffne dein Handy und lies es.";
                }
            case "es":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "¡Tienes una coincidencia cerca con el usuario " + u + ", distancia: " + d + ", mira en tu móvil.";
                    case "interests_match":
                    case "match_interests":
                        return "Se ha detectado una coincidencia de intereses con el usuario " + u + ": intereses: " + d + " - mira en tu móvil.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "¡Solicitud de chat entrante! El usuario " + u + " quiere chatear contigo, ¿aceptar o rechazar?";
                    default:
                        return "Tienes una nueva ventana de aprobación: abre tu móvil y léela.";
                }
            case "fr":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Tu as un match à proximité avec l'utilisateur " + u + ", distance : " + d + ", regarde sur ton mobile.";
                    case "interests_match":
                    case "match_interests":
                        return "Une correspondance d'intérêts a été détectée avec l'utilisateur " + u + " : intérêts : " + d + " - regarde sur ton mobile.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Demande de chat entrante ! L'utilisateur " + u + " veut discuter avec toi, accepter ou refuser ?";
                    default:
                        return "Vous avez une nouvelle fenêtre d'approbation - ouvrez votre mobile et lisez-la.";
                }
            case "it":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Hai un match nelle vicinanze con l'utente " + u + ", distanza: " + d + ", guarda sul tuo cellulare.";
                    case "interests_match":
                    case "match_interests":
                        return "È stata rilevata una corrispondenza di interessi con l'utente " + u + ": interessi: " + d + " - guarda sul tuo cellulare.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Richiesta di chat in arrivo! L'utente " + u + " vuole chattare con te, accettare o rifiutare?";
                    default:
                        return "Hai una nuova finestra di approvazione - apri il cellulare e leggila.";
                }
            case "pl":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Masz dopasowanie w pobliżu z użytkownikiem " + u + ", odległość: " + d + ", spójrz na telefon.";
                    case "interests_match":
                    case "match_interests":
                        return "Wykryto dopasowanie zainteresowań z użytkownikiem " + u + ": zainteresowania: " + d + " - spójrz na telefon.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Przychodzące zaproszenie do czatu! Użytkownik " + u + " chce z tobą porozmawiać, zaakceptować czy odrzucić?";
                    default:
                        return "Masz nowe okienko do zatwierdzenia - otwórz telefon i przeczytaj je.";
                }
            case "hu":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Találatod van a közelben " + u + " felhasználóval, távolság: " + d + ", nézd meg a mobilodat.";
                    case "interests_match":
                    case "match_interests":
                        return "Érdeklődési kör egyezést észleltünk " + u + " felhasználóval: érdeklődési körök: " + d + " - nézd meg a mobilodat.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Bejövő csevegési kérelem! " + u + " felhasználó csevegni szeretne veled, elfogadod vagy elutasítod?";
                    default:
                        return "Új jóváhagyási ablakod van - nyisd meg a telefonodat és olvasd el.";
                }
            case "ru":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "У тебя совпадение поблизости с пользователем " + u + ", расстояние: " + d + ", посмотри в телефон.";
                    case "interests_match":
                    case "match_interests":
                        return "Обнаружено совпадение интересов с пользователем " + u + ": интересы: " + d + " - посмотри в телефон.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Входящий запрос в чат! Пользователь " + u + " хочет пообщаться с тобой, принять или отклонить?";
                    default:
                        return "У тебя новое окно для одобрения - открой телефон и прочитай его.";
                }
            case "uk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "У тебе є збіг поблизу з користувачем " + u + ", відстань: " + d + ", подивись у телефон.";
                    case "interests_match":
                    case "match_interests":
                        return "Виявлено збіг інтересів з користувачем " + u + ": інтереси: " + d + " - подивись у телефон.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Вхідний запит у чат! Користувач " + u + " хоче поспілкуватися з тобою, прийняти чи відхилити?";
                    default:
                        return "У тебе нове вікно для схвалення - відкрий телефон і прочитай його.";
                }
            default: // Predvolená angličtina
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "You have a match nearby, with user " + u + ", distance: " + d + ", look on your mobile";
                    case "interests_match":
                    case "match_interests":
                        return "You have interests match detected with user " + u + ": interests: " + d + " - look on mobile";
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
            // Tichý kanál pre Huawei a zamedzenie rušenia hovoreného slova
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
