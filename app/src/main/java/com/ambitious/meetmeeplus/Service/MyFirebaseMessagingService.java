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

        // 🛠️ HLAVNÝ FIX: Ignorujeme v lište iba nové správy, ak četujeme, ale Matches chceme prehrať vždy!
        if (ChatActivity.isChatActivityActive && "new_message".equals(type)) {
            return;
        }

        if (title != null && !title.isEmpty()) {
            showNotification(title, body, type);

            if (!com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "voice_enabled", "1").equals("1")) return;

            final String finalType = type;

            // 🎙️ Priamy rečový generátor spustený na pozadí pre tri hlášky
            speakDirect(finalType);
        }
    }

    private void speakDirect(String type) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (tts != null) {
                executeSpeech(type);
            } else {
                // Vynútime spoľahlivý Google balíček, aby sme obišli nekompatibilné Huawei moduly!
                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {
                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                        executeSpeech(type);
                    }
                }, "com.google.android.tts");
            }
        });
    }

    private void executeSpeech(String type) {
        if (tts == null) return;

        String langCode = com.ambitious.meetmeeplus.App.MySharedPref.getData(getApplicationContext(), "lng", "en").trim().toLowerCase();
        Locale locale = getLocaleForCode(langCode);

        // 🛠️ KĽÚČOVÁ ZMENA: Posielame title (meno) ako tretí parameter do getEventText

        String textToSpeak = getEventText(langCode, type, "");

        int result = tts.setLanguage(locale);

        // Ochrana podla SelectLanguage: ak v mobile chýba SK hlas, vnútime EN ako default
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

    // 🎙️ Lokalizované hlášky s dynamickým menom používateľa
    // 🎙️ Aktualizovaná metóda getEventText s pridanou poľštinou (PL)
    // 🎙️ Kompletných 11 jazykov s prekladom slova "niekto"
    private String getEventText(String lang, String type, String username) {
        // ⏱️ Poistka: Automatický preklad slova "niekto" pre všetkých 11 jazykov
        String u;
        switch (lang) {
            case "sk": u = (username == null || username.trim().isEmpty()) ? "niekto" : username; break;
            case "cs": u = (username == null || username.trim().isEmpty()) ? "někdo" : username; break;
            case "pl": u = (username == null || username.trim().isEmpty()) ? "ktoś" : username; break;
            case "de": u = (username == null || username.trim().isEmpty()) ? "jemand" : username; break;
            case "es": u = (username == null || username.trim().isEmpty()) ? "alguien" : username; break;
            case "fr": u = (username == null || username.trim().isEmpty()) ? "quelqu'un" : username; break;
            case "it": u = (username == null || username.trim().isEmpty()) ? "qualcuno" : username; break;
            case "hu": u = (username == null || username.trim().isEmpty()) ? "valaki" : username; break;
            case "ru": u = (username == null || username.trim().isEmpty()) ? "кто-то" : username; break;
            case "uk": u = (username == null || username.trim().isEmpty()) ? "хтось" : username; break;
            default: u = (username == null || username.trim().isEmpty()) ? "someone" : username; break;
        }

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
            case "pl":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Masz dopasowanie w pobliżu!";
                    case "interests_match":
                    case "match_interests":
                        return "Macie wspólne zainteresowania!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Przychodzące zaproszenie do czatu! Użytkownik " + u + " chce z tobą porozmawiać, zaakceptować czy odrzucić?";
                    default:
                        return "Masz nowe okienko do zatwierdzenia! Otwórz telefon i przeczytaj je.";
                }
            case "de":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Du hast ein Match in der Nähe!";
                    case "interests_match":
                    case "match_interests":
                        return "Ihr habt gemeinsame Interessen!";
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
                        return "¡Tienes una coincidencia cerca!";
                    case "interests_match":
                    case "match_interests":
                        return "¡Tienen intereses comunes!";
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
                        return "Tu as un match à proximité !";
                    case "interests_match":
                    case "match_interests":
                        return "Vous partagez des intérêts communs !";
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
                        return "Hai un match nelle vicinanze!";
                    case "interests_match":
                    case "match_interests":
                        return "Avete interessi in comune!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Richiesta di chat in arrivo! L'utente " + u + " vuole chattare con te, accettare o rifiutare?";
                    default:
                        return "Hai una nuova finestra di approvazione - apri il cellulare e leggila.";
                }
            case "hu":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Találatod van a közelben!";
                    case "interests_match":
                    case "match_interests":
                        return "Közös érdeklődési körötök van!";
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
                        return "У тебя совпадение поблизости!";
                    case "interests_match":
                    case "match_interests":
                        return "У вас общие интересы!";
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
                        return "У тебе є збіг поблизу!";
                    case "interests_match":
                    case "match_interests":
                        return "У вас спільні інтереси!";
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

