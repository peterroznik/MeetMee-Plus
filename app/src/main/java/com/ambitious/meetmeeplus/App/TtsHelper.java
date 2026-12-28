package com.ambitious.meetmeeplus.App;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

public class TtsHelper {
    private static TtsHelper instance;
    private TextToSpeech tts;
    private boolean isInitialized = false;


    private TtsHelper(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true;
                Log.d("TtsHelper", "Engine úspešne spustený.");
            }
        });
    }

    public static synchronized TtsHelper getInstance(Context context) {
        if (instance == null) {
            instance = new TtsHelper(context);
        }
        return instance;
    }

    // 🎙️ Hlavná metóda na prečítanie ľubovoľného textu podľa typu udalosti
    public void speakEvent(Context context, String eventType) {
        if (!isInitialized || tts == null) return;

        String langCode = getData(context, "lng", "en").toLowerCase();
        Locale locale = getLocale(langCode);
        String textToSpeak = getEventText(langCode, eventType);

        int result = tts.setLanguage(locale);
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "event_speech");
        }
    }

    // 🎙️ Metóda na prečítanie konkrétnej prijatej správy v chate
    public void speakRawText(Context context, String text) {
        if (!isInitialized || tts == null || text == null) return;

        String langCode = getData(context, "lng", "en").toLowerCase();
        Locale locale = getLocale(langCode);

        int result = tts.setLanguage(locale);
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "raw_speech");
        }
    }

    private Locale getLocale(String langCode) {
        switch (langCode) {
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

    // Databáza preložených fráz pre tvoje udalosti
    private String getEventText(String lang, String eventType) {
        boolean isDistance = "match_distance".equals(eventType);
        boolean isInterests = "match_interests".equals(eventType);
        boolean isNewMsg = "new_message".equals(eventType);
        boolean isIncomingChat = "incoming_chat".equals(eventType);


        switch (lang) {
            case "sk":
                if (isDistance) return "Máš zhodu na blízku!";
                if (isInterests) return "Máte spoločné záujmy!";
                if (isIncomingChat) return "Prichádzajúca požiadavka na čet!";
                return "Nová správa!";
            case "cs":
                if (isDistance) return "Máš shodu nablízku!";
                if (isInterests) return "Máte společné zájmy!";
                if (isIncomingChat) return "Příchozí požadavek na chat!";
                return "Nová zpráva!";
            case "de":
                if (isDistance) return "Du hast ein Match in der Nähe!";
                if (isInterests) return "Ihr habt gemeinsame Interessen!";
                if (isIncomingChat) return "Eingehende Chat-Anfrage!";
                return "Neue Nachricht!";
            case "es":
                if (isDistance) return "¡Tienes una coincidencia cerca!";
                if (isInterests) return "¡Tienen intereses comunes!";
                if (isIncomingChat) return "¡Solicitud de chat entrante!";
                return "¡Nuevo mensaje!";
            case "fr":
                if (isDistance) return "Tu as un match à proximité !";
                if (isInterests) return "Vous partagez des intérêts communs !";
                if (isIncomingChat) return "Demande de chat entrante !";
                return "Nouveau message !";
            case "it":
                if (isDistance) return "Hai un match nelle vicinanze!";
                if (isInterests) return "Avete interessi in comune!";
                if (isIncomingChat) return "Richiesta di chat in arrivo!";
                return "Nuovo messaggio!";
            case "pl":
                if (isDistance) return "Masz dopasowanie w pobliżu!";
                if (isInterests) return "Macie wspólne zainteresowania!";
                if (isIncomingChat) return "Przychodzące zaproszenie do czatu!";
                return "Nowa wiadomość!";
            case "hu":
                if (isDistance) return "Találatod van a közelben!";
                if (isInterests) return "Közös érdeklődési körötök van!";
                if (isIncomingChat) return "Bejövő csevegési kérelem!";
                return "Új üzenet!";
            case "ru":
                if (isDistance) return "У тебя совпадение поблизости!";
                if (isInterests) return "У вас общие интересы!";
                if (isIncomingChat) return "Входящий запрос в чат!";
                return "Новое сообщение!";
            case "uk":
                if (isDistance) return "У тебе є збіг поблизу!";
                if (isInterests) return "У вас спільні інтереси!";
                if (isIncomingChat) return "Вхідний запит у чат!";
                return "Нове повідомлення!";
            default:
                if (isDistance) return "You have a match nearby!";
                if (isInterests) return "You share common interests!";
                if (isIncomingChat) return "Incoming chat request!";
                return "New message!";
        }

    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
