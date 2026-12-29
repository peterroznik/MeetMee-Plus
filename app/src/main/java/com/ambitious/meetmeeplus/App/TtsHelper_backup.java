package com.ambitious.meetmeeplus.App;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

public class TtsHelper_backup {
    private static TtsHelper_backup instance;
    private TextToSpeech tts;
    private boolean isInitialized = false;

    // Počítadlá pokusov pre asynchrónny štart
    private int initRetryCount = 0;
    private int rawRetryCount = 0;

    private TtsHelper_backup(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true;
                Log.d("TtsHelper", "Engine úspešne spustený s kvalitným hlasom.");
            } else {
                Log.e("TtsHelper", "CHYBA: Inicializácia TextToSpeech zlyhala: " + status);
            }
        });
    }

    public static synchronized TtsHelper_backup getInstance(Context context) {
        if (instance == null) {
            instance = new TtsHelper_backup(context);
        }
        return instance;
    }

    // 🎙️ VRÁTENÁ METÓDA PRE HLÁŠKY V MAIN_ACTIVITY A SLUŽBÁCH
    public void speakEvent(Context context, String eventType) {
        if (tts == null) return;

        // ⏱️ OCHRANA: Ak engine ešte neštartoval, počkáme 1.5 sekundy a skúsime znova (max 3-krát)
        if (!isInitialized) {
            if (initRetryCount < 3) {
                initRetryCount++;
                Log.w("TtsHelper", "Čakám na štart hlasu speakEvent (pokus " + initRetryCount + ")...");
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    speakEvent(context, eventType);
                }, 1500);
            } else {
                initRetryCount = 0;
            }
            return;
        }
        initRetryCount = 0;

        String langCode = getData(context, "lng", "en").trim().toLowerCase();
        Locale locale = getLocale(langCode);
        String textToSpeak = getEventText(langCode, eventType);

        Log.d("TtsHelper", "Načítaný jazyk: " + langCode + " | Hláška: " + textToSpeak);

        int result = tts.setLanguage(locale);
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "event_speech");
        } else {
            Log.e("TtsHelper", "Chyba: Jazyk " + langCode + " nie je podporovaný.");
        }
    }

    // 🎙️ Metóda na prečítanie konkrétnej prijatej správy v chate
    public void speakRawText(Context context, String text) {
        if (tts == null || text == null) return;

        // ⏱️ OCHRANA: Čakacia slučka pre čítanie prijatých správ (max 3-krát)
        if (!isInitialized) {
            if (rawRetryCount < 3) {
                rawRetryCount++;
                Log.w("TtsHelper", "Čakám na štart hlasu speakRawText (pokus " + rawRetryCount + ")...");
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    speakRawText(context, text);
                }, 1500);
            } else {
                rawRetryCount = 0;
            }
            return;
        }
        rawRetryCount = 0;

        String langCode = getData(context, "lng", "en").toLowerCase();
        Locale locale = getLocale(langCode);

        int result = tts.setLanguage(locale);
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "raw_speech");
        } else {
            Log.e("TtsHelper", "Chyba: Jazyk " + langCode + " nie je podporovaný pre čítanie správy!");
        }
    }

    private Locale getLocale(String langCode) {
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

    private String getEventText(String lang, String eventType) {
        boolean isDistance = "match_distance".equals(eventType) || "nearby_match".equals(eventType);
        boolean isInterests = "match_interests".equals(eventType) || "interests_match".equals(eventType);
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
