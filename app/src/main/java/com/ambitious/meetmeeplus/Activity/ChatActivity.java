package com.ambitious.meetmeeplus.Activity;

//import static androidx.core.app.ServiceCompat.startForeground;
import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;
//import static com.google.firebase.messaging.Constants.MessageNotificationKeys.NOTIFICATION_ID;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.ChatLVAdapter;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.database.annotations.Nullable;

import org.apache.commons.lang3.StringEscapeUtils;
import org.json.JSONObject;

import de.hdodenhof.circleimageview.CircleImageView;

import android.speech.tts.TextToSpeech;
import java.util.Locale;

import android.speech.RecognizerIntent;
import android.widget.Toast;

import android.speech.RecognitionListener;

import android.speech.SpeechRecognizer;

import android.os.Bundle;

import java.util.ArrayList;

import java.util.HashMap;

import java.util.Map;

import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.firebase.firestore.FieldValue;

import com.ambitious.meetmeeplus.Service.SpeechAIFormatter; // Naša AI trieda [2]

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.Query;

import android.content.Intent;

import android.speech.RecognizerIntent;

import android.speech.SpeechRecognizer;

import android.speech.RecognizerIntent;

import com.google.firebase.Timestamp; // Pridaj tento import na začiatok

import android.content.pm.ServiceInfo;

import androidx.core.content.ContextCompat;

import android.Manifest;

import android.content.pm.PackageManager;



public class ChatActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private String name, sender_id, receiver_id;
    private AppCompatTextView txt_name, txt_age;
    private CircleImageView profile_image;
    private ListView chatRecyclerView; // Hoci sa volá RecyclerView, je to ListView
    private AppCompatEditText edt_message;
    private RelativeLayout lay_user;
    private AppCompatImageView img_send;
    private com.google.firebase.firestore.ListenerRegistration chatListener;

    private TextToSpeech tts;
    private boolean isTtsInitialized = false;
    private int ttsRetryCount = 0;

    //private int previousMessageCount = -1; // Sleduje počet správ v čate pre hlasové čítanie
    //private long lastMessageTimestamp = -1; // Sleduje čas poslednej prečítanej správy

    // 🎙️ Globálna statická premenná (Sleduje, či je čet otvorený)
    public static boolean isChatActivityActive = false;

    private String lastMessageText = ""; // Sleduje text poslednej prečítanej správy

    private android.speech.SpeechRecognizer speechRecognizer;
    private Intent speechRecognizerIntent;
    private boolean isAutoVoiceActive = false; // Zapína/vypína hands-free slučku

    private long lastMessageTimestamp = -1; // Sleduje unikátny čas poslednej prečítanej správy

    // Súbor: ChatActivity.java -> Globálne premenné triedy (Zmazaná isAutoVoiceActive slučka!)

    private int previousMessageCount = -1;
    private ImageView btn_mute;

    private android.media.AudioManager audioManager;

    private int originalMediaVolume = -1;

    private int originalSystemVolume = -1;

    private String currentUserId;

    private String activeChatPartnerId;

    private String currentChatId;


    private Intent speechIntent;


    // Súbor: ChatActivity.java -> Metóda: onCreate()
// 🛠️ OPRAVENÝ BLOK PRE BEZPEČNÉ ZÍSKANIE ID BEZ PÁDU:

    // Súbor: ChatActivity.java -> Metóda: onCreate()
// 🛠️ KÓD PREČISTENÝ BEZ FIRESTORE_HELPERA:

    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_chat);


        speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sk-SK");

        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "sk-SK");

        speechIntent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true);


        // 1. Prvotné načítanie ID z Intentu [2]

        currentChatId = getIntent().getStringExtra("CHAT_ID");

        if (currentChatId == null) {

            currentChatId = getIntent().getStringExtra("MATCH_ID");

        }

        if (currentChatId == null) {

            currentChatId = getIntent().getStringExtra("chat_id");

        }

        if (currentChatId == null) {

            currentChatId = getIntent().getStringExtra("match_id");

        }


        activeChatPartnerId = getIntent().getStringExtra("RECEIVER_ID");


        findId();

        edt_message.setHint("or press finger for 3s to show voice input");


        // 2. Načítanie ID odosielateľa a príjemcu [2]

        sender_id = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();


        receiver_id = getIntent().getStringExtra("partner_id");

        if (receiver_id == null) {

            receiver_id = getIntent().getStringExtra("receiver_id");

        }

        if (receiver_id == null) {

            String matchId = getIntent().getStringExtra("MATCH_ID");

            if (matchId != null) {

                String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();

                receiver_id = matchId.replace(myUid, "").replace("_", "");

            }

        }


        // 3. Poistka pred zatvorením okna (ak ID chýba) [2]

        if (receiver_id == null || receiver_id.trim().isEmpty()) {

            Log.e("ChatActivity", "Chyba: receiver_id je null! Zatváram aktivitu.");

            finish();

            return;

        }


        // 🌟 4. KĽÚČOVÉ MIESTO: Tu už máme sender_id aj receiver_id 100% načítané! [2]

        if (currentChatId == null && sender_id != null) {

            if (sender_id.compareTo(receiver_id) < 0) {

                currentChatId = sender_id + "_" + receiver_id;

            } else {

                currentChatId = receiver_id + "_" + sender_id;

            }

            Log.d("ChatActivity", "🌟 Úspešne vygenerované automatické Chat ID: [" + currentChatId + "]");

        }



        name = getIntent().getStringExtra("name"); // Nevyvolá pád ak je Intent prázdny

        if (name == null || name.trim().isEmpty()) {

            name = "Partner"; // Záložné meno, ak žiadne meno nebolo poslané [2]

        }

        txt_name.setText(name);

        // Súbor: ChatActivity.java -> Metóda: onCreate()
        Log.d("Chat_TTS", "Spúšťam čet: Moje ID (sender_id) = [" + sender_id + "] | ID partnera (receiver_id) = [" + receiver_id + "]");


        getUsersCall(back_btn);


        ArrayList<String> permissions = new ArrayList<>();


        // 🎙️ Požiadame o povolenie na mikrofón (ak ešte nie je udelené)
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            permissions.add(Manifest.permission.RECORD_AUDIO);

        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            // 🌟 Pridaj typ služby FOREGROUND_SERVICE_TYPE_LOCATION ako tretí parameter!

            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);

        }

        if (!permissions.isEmpty()) {

            androidx.core.app.ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), 1);

        } else {

            // Ak sú už povolenia udelené, naštartujeme na pozadí službu polohy

            startMyLocationService();

        }



        // Inicializácia bezokienkového SpeechRecognizer
        if (android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = android.speech.SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizerIntent = new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            speechRecognizerIntent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

            String langCode = getData(this, "lng", "en").trim().toLowerCase();
            speechRecognizerIntent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, langCode);

            speechRecognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    muteBeep(false); // 🔊 Odmlčíme hneď, ako mikrofón načúva
                    Log.d("Chat_STT", "Mikrofón ticho počúva...");
                }

                @Override
                public void onBeginningOfSpeech() {
                }

                @Override
                public void onRmsChanged(float rmsdB) {
                }

                @Override
                public void onBufferReceived(byte[] buffer) {
                }

                @Override
                public void onEndOfSpeech() {
                }

                @Override
                public void onError(int error) {
                    ChatActivity.this.runOnUiThread(() -> {
                        // 1. Vždy najprv uvoľníme starú reláciu nahrávania
                        releaseSpeechRecognizer();

                        // 2. 🌟 KĽÚČOVÁ OPRAVA: Znova naštartujeme IBA vtedy, ak je hands-free zapnutý!
                        if (isAutoVoiceActive) {
                            restartTimeDelayed(); // Volá bezpečný reštart o 1.5 sekundy (žiadne sekanie a rekurzia)
                        }
                    });
                }


                @Override
                public void onResults(Bundle results) {


                    // ... tu prebehne tvoje Firebase AI formátovanie a odoslanie do Firestore

                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String rawSpeechText = matches.get(0); // Surový prepis bez diakritiky

                        releaseSpeechRecognizer(); // Najprv uvoľni mikrofón

                        // 2. Asynchrónne formátovanie pomocou Firebase AI

                        com.google.common.util.concurrent.ListenableFuture<String> future =

                                SpeechAIFormatter.formatSpeechText(rawSpeechText);


                        // 1. Spustenie asynchrónneho Firebase AI formátovania (čistá Guava verzia)
                        //ListenableFuture<String> future = SpeechAIFormatter.formatSpeechText(rawSpeechText);

                        Futures.addCallback(future, new FutureCallback<String>() {
                            @Override
                            public void onSuccess(String result) {
                                // Spustí sa úspešne na hlavnom vlákne, výsledok pošli do Firestore [2]
                                sendFormattedMessageToFirestore(result);
                            }

                            @Override
                            public void onFailure(Throwable t) {
                                // Bezpečný fallback pri výpadku siete alebo akejkoľvek chybe
                                sendFormattedMessageToFirestore(rawSpeechText);
                            }
                        }, androidx.core.content.ContextCompat.getMainExecutor(ChatActivity.this)); // Odkaz na tvoju Aktivitu
                    }
                }


                @Override
                public void onPartialResults(Bundle partialResults) {
                }

                @Override
                public void onEvent(int eventType, Bundle params) {
                }
            });
        } else {

            Log.e("Chat_STT", "CHYBA: Služba rozpoznávania hlasu nie je pre aplikáciu viditeľná! Skontroluj queries v manifeste.");

            Toast.makeText(this, "Hlasové služby nie sú dostupné.", Toast.LENGTH_SHORT).show();

        }


        audioManager = (android.media.AudioManager) getSystemService(Context.AUDIO_SERVICE);


    }
    // Súbor: ChatActivity.java -> Metóda: onResume()

    @Override

    protected void onResume() {

        super.onResume();

        saveData(this, "isChatOn", "1");

        isChatActivityActive = true;

        if (chatListener == null) {

            startListeningForMessages();

        }

    }


    private void stopUpdates() {
        if (chatListener != null) {
            chatListener.remove();
            chatListener = null;
        }
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        txt_name = findViewById(R.id.txt_name);
        txt_age = findViewById(R.id.txt_age);
        profile_image = findViewById(R.id.profile_image);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        edt_message = findViewById(R.id.edt_message);
        img_send = findViewById(R.id.img_send);
        lay_user = findViewById(R.id.lay_user);

        back_btn.setOnClickListener(this);
        img_send.setOnClickListener(this);

        // 🎙️ Dlhým podržaním prsta vyvoláme hlasové zadávanie
        edt_message.setOnLongClickListener(v -> {
            isAutoVoiceActive = !isAutoVoiceActive; // Prepneme režim

            if (isAutoVoiceActive) {
                Toast.makeText(this, "Hlasový Hands-free režim zapnutý!", Toast.LENGTH_SHORT).show();

                // 🎧 1. Zálohujeme pôvodné hlasitosti používateľa
                originalMediaVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC);
                originalSystemVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_SYSTEM);

                // 🎧 2. Stíšime systémové zvuky a médiá na nulu (okamžite umlčí pípnutie mikrofónu!)
                audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
                audioManager.setStreamVolume(android.media.AudioManager.STREAM_SYSTEM, 0, 0);

                startListeningSession();
            } else {
                Toast.makeText(this, "Hands-free režim vypnutý.", Toast.LENGTH_SHORT).show();

                releaseSpeechRecognizer(); // Vypne mikrofón

                // 🎧 3. Obnovíme pôvodné hlasitosti pri vypnutí
                if (originalMediaVolume != -1) {
                    audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, originalMediaVolume, 0);
                    audioManager.setStreamVolume(android.media.AudioManager.STREAM_SYSTEM, originalSystemVolume, 0);
                }
                if (speechRecognizer != null) speechRecognizer.stopListening();
            }
            return true;
        });
    }

        @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == img_send) {
            insertChat();
        }
    }

    private void getUsersCall(final View v) {

        com.ambitious.meetmeeplus.App.FirestoreHelper.getUserProfile(receiver_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {

            @Override

            public void onSuccess(JSONObject object) {

                // 🛠️ KĽÚČOVÁ POISTKA PROTI PÁDU: Ak profil neexistuje, bezpečne vyskočíme z metódy bez crashu!

                if (object == null) {

                    Log.e("ChatActivity", "Chyba: Profil používateľa v databáze neexistuje.");

                    return;

                }

                try {

                    txt_name.setText(object.optString("name", name));

                    String dobStr = object.optString("dob", "");

                    if (dobStr.contains("-")) {
                        String[] parts = dobStr.split("-");
                        if (parts.length == 3 && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            int age = java.time.Period.between(java.time.LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])), java.time.LocalDate.now()).getYears();
                            txt_age.setText(age + " Years");
                        }
                    }

                    Glide.with(ChatActivity.this)
                            .load(object.optString("user_image", ""))
                            .placeholder(R.drawable.logo_1)
                            .into(profile_image);

                    lay_user.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("ChatActivity", "Failed to fetch user profile: " + errorMessage);
            }
        });
    }

    private void insertChat() {
        if (!edt_message.getText().toString().equalsIgnoreCase("")) {
            String msg = StringEscapeUtils.escapeJava(edt_message.getText().toString());
            edt_message.setText("");
            insert_chat(edt_message, msg.trim());
        }
    }

    private void insert_chat(final View v, String message) {
        com.ambitious.meetmeeplus.App.FirestoreHelper.sendChatMessage(sender_id, receiver_id, message, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.e("Insert Chat", "---->Success Firestore");
            }

            @Override
            public void onFailure(String errorMessage) {
                CustomSnakbar.showErrorSnakabar(ChatActivity.this, v, errorMessage);
            }
        });
    }

    // Súbor: ChatActivity.java -> Metóda: speakText (Prepíš celú metódu)
// Súbor: ChatActivity.java -> Metóda: speakText (Kompletne dohraná bez odstrihnutia)
    // Súbor: ChatActivity.java -> Metóda: speakText (Zosúladená s tvojou 100% funkčnou šablónou)
    private void speakText(String text) {
        if (text == null) return; // 🛠️ Odstránili sme podmienku voice_enabled, aby sme vylúčili stíšenie v pamäti!

        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            // 🎙️ Natívne načítanie jazyka
            String langCode = "en";
            try {
                langCode = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();
                if (langCode == null || langCode.isEmpty()) {
                    langCode = this.getResources().getConfiguration().locale.getLanguage();
                }
                if (langCode.contains("-")) {
                    langCode = langCode.split("-")[0];
                }
            } catch (Exception e) {
                langCode = "en";
            }
            langCode = langCode.trim().toLowerCase();
            Locale locale = getLocaleForCode(langCode);

            if (tts != null) {
                tts.setLanguage(locale);
                tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");
            } else {
                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {
                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                        tts.setLanguage(locale);
                        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");
                    }
                });
            }
        });
    }





    // Súbor: ChatActivity.java -> Metóda: getLocaleForCode (Kompletne dohraná)
// Súbor: ChatActivity.java -> Metóda: getLocaleForCode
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



    private void startVoiceInput() {
        if (speechRecognizer != null && isAutoVoiceActive) {
            muteBeep(true); // 🔇 Umlčíme pípnutie mikrofónu pred štartom!
            speechRecognizer.startListening(speechRecognizerIntent);
        }
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 150 && resultCode == RESULT_OK && data != null) {
            java.util.ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String spokenText = result.get(0);
                String formattedText = formatSpokenPunctuation(spokenText);

                if (!formattedText.trim().isEmpty()) {
                    insert_chat(edt_message, formattedText.trim());
                }
            }
        }
    }


    private String formatSpokenPunctuation(String text) {
        if (text == null) return "";
        return text
                .replaceAll("(?i)\\s+bodka\\b\\s*", ". ")
                .replaceAll("(?i)\\s+čiarka\\b\\s*", ", ")
                .replaceAll("(?i)\\s+otáznik\\b\\s*", "? ")
                .replaceAll("(?i)\\s+výkričník\\b\\s*", "! ")
                .replaceAll("(?i)\\s+nový riadok\\b\\s*", "\n")
                .trim();
    }

// 🔇 Pomocná funkcia na dočasné stíšenie pípania mikrofónu

    private void muteBeep(boolean mute) {

        android.media.AudioManager am = (android.media.AudioManager) getSystemService(Context.AUDIO_SERVICE);

        if (am != null) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                am.adjustStreamVolume(android.media.AudioManager.STREAM_SYSTEM, mute ? android.media.AudioManager.ADJUST_MUTE : android.media.AudioManager.ADJUST_UNMUTE, 0);

                am.adjustStreamVolume(android.media.AudioManager.STREAM_NOTIFICATION, mute ? android.media.AudioManager.ADJUST_MUTE : android.media.AudioManager.ADJUST_UNMUTE, 0);

            } else {

                am.setStreamMute(android.media.AudioManager.STREAM_SYSTEM, mute);

                am.setStreamMute(android.media.AudioManager.STREAM_NOTIFICATION, mute);

            }

        }

    }

    private void sendFormattedMessageToFirestore(String text) {
        if (sender_id == null || receiver_id == null || currentChatId == null) {
            Log.e("ChatError", "Chyba: Niektoré z ID je null!");
            return;
        }

        Map<String, Object> message = new HashMap<>();
        message.put("sender_id", sender_id);
        message.put("receiver_id", receiver_id);
        message.put("chat_id", currentChatId);
        message.put("chat_message", text); // 🌟 Zjednotené na "chat_message"
        message.put("timestamp", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection("chats")
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    Log.d("ChatSuccess", "Správa odoslaná: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e("ChatError", "Chyba zápisu: ", e);
                });
    }



    private void startListeningSession() {
        // 1. Bezpečné uvoľnenie a zničenie predchádzajúceho mikrofónu [2]
        releaseSpeechRecognizer();

        // 2. Vytvorenie úplne novej čistej inštancie
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);

        // 3. Priradenie nového anonymného poslucháča priamo v mieste volania [2]
        speechRecognizer.setRecognitionListener(new android.speech.RecognitionListener() {

            @Override
            public void onReadyForSpeech(android.os.Bundle params) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}


            @Override
            public void onError(int error) {
                ChatActivity.this.runOnUiThread(() -> {
                    // 1. Vždy najprv uvoľníme starú reláciu nahrávania
                    releaseSpeechRecognizer();

                    // 2. 🌟 KĽÚČOVÁ OPRAVA: Znova naštartujeme IBA vtedy, ak je hands-free zapnutý!
                    if (isAutoVoiceActive) {
                        restartTimeDelayed(); // Volá bezpečný reštart o 1.5 sekundy (žiadne sekanie a rekurzia)
                    }
                });
            }


            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String rawSpeechText = matches.get(0);
                    releaseSpeechRecognizer(); // Uvoľni starý

                    com.google.common.util.concurrent.ListenableFuture<String> future = SpeechAIFormatter.formatSpeechText(rawSpeechText);
                    Futures.addCallback(future, new FutureCallback<String>() {
                        @Override
                        public void onSuccess(String result) {
                            sendFormattedMessageToFirestore(result);
                            restartTimeDelayed(); // 🌟 REŠTART PO ÚSPEŠNOM ODOSLANÍ
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            sendFormattedMessageToFirestore(rawSpeechText);
                            restartTimeDelayed(); // 🌟 REŠTART PRI ZLYHANÍ AI
                        }
                    }, ContextCompat.getMainExecutor(ChatActivity.this));
                }
            }


            @Override
            public void onPartialResults(android.os.Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, android.os.Bundle params) {}
        });

        // 4. Spustenie nahrávania s naším pripraveným sk-SK intentom
        speechRecognizer.startListening(speechIntent);
    }

    private void releaseSpeechRecognizer() {

        if (speechRecognizer != null) {

            speechRecognizer.stopListening();

            speechRecognizer.cancel();

            speechRecognizer.destroy(); // 💥 Kľúčové uvoľnenie hardvéru!

            speechRecognizer = null;

        }

    }
    private void startListeningForMessages() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();


        // 🔒 Tento dopyt je 100% bezpečný pre Firestore pravidlá [2]

        Query query = db.collection("chats")

                .where(Filter.and(

                        Filter.equalTo("chat_id", currentChatId),

                        Filter.or(

                                Filter.equalTo("sender_id", sender_id),

                                Filter.equalTo("receiver_id", sender_id)

                        )

                ))

                .orderBy("timestamp", Query.Direction.ASCENDING);


        chatListener = query.addSnapshotListener((value, error) -> {

            if (error != null) {

                Log.e("FirestoreChat", "Chyba načítania správ: ", error);

                return;

            }


            if (value != null) {

                ArrayList<com.ambitious.meetmeeplus.Result.ChatResult> resultList = new ArrayList<>();

                for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {

                    com.ambitious.meetmeeplus.Result.ChatResult msg = doc.toObject(com.ambitious.meetmeeplus.Result.ChatResult.class);

                    if (msg != null) {

                        resultList.add(msg);

                    }

                }


                ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, resultList);

                chatRecyclerView.setAdapter(adapter);

                chatRecyclerView.setSelection(adapter.getCount() - 1);


                // 🎙️ Integrované hlasové čítanie poslednej prichádzajúcej správy [2]

                int currentCount = resultList.size();

                if (currentCount > 0) {

                    com.ambitious.meetmeeplus.Result.ChatResult lastMessage = resultList.get(currentCount - 1);

                    String msgText = lastMessage.getChatMessage();


                    if (lastMessageText.isEmpty()) {

                        lastMessageText = msgText != null ? msgText : "";

                    } else if (msgText != null && !lastMessageText.equals(msgText)) {

                        lastMessageText = msgText;


                        String myLiveUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();

                        if (lastMessage.getSenderId() != null && !myLiveUid.equals(lastMessage.getSenderId())) {

                            String cleanMessage = org.apache.commons.lang3.StringEscapeUtils.unescapeJava(msgText);

                            speakText(cleanMessage); // Bezpečne prečíta novú správu partnera [2]

                        }

                    }

                }

            }

        });

    }

    @Override
    protected void onPause() {
        stopUpdates();
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveData(this, "isChatOn", "0");
        isChatActivityActive = false;
    }

    @Override
    protected void onDestroy() {
        stopUpdates();
        super.onDestroy();
        saveData(this, "isChatOn", "0");
        isChatActivityActive = false;

        // Obnovenie hlasitostí
        if (originalMediaVolume != -1 && audioManager != null) {
            audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, originalMediaVolume, 0);
            audioManager.setStreamVolume(android.media.AudioManager.STREAM_SYSTEM, originalSystemVolume, 0);
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }

    private void startMyLocationService() {
        try {
            // Bezpečne naštartuje tvoju LocationService na pozadí
            Intent serviceIntent = new Intent(this, Class.forName("com.ambitious.meetmeeplus.Service.LocationService"));
            ContextCompat.startForegroundService(this, serviceIntent);
        } catch (ClassNotFoundException e) {
            Log.w("ChatActivity", "Trieda LocationService zatiaľ neexistuje. Ak službu nepoužívaš, tento štart ignoruj.");
        }
    }
    private void restartTimeDelayed() {
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (isAutoVoiceActive) {
                audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);

                // 🌟 OPRAVA: Voláme startListeningSession() namiesto startVoiceInput()!
                startListeningSession();
            }
        }, 1500);
    }


}

