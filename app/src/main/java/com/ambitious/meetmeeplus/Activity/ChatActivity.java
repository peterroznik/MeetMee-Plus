package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Context;
import android.content.Intent;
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
import com.google.firebase.database.annotations.Nullable;

import org.apache.commons.lang3.StringEscapeUtils;
import org.json.JSONObject;

import de.hdodenhof.circleimageview.CircleImageView;

import android.speech.tts.TextToSpeech;
import java.util.Locale;

import android.speech.RecognizerIntent;
import android.widget.Toast;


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



    // Súbor: ChatActivity.java -> Metóda: onCreate()
// 🛠️ OPRAVENÝ BLOK PRE BEZPEČNÉ ZÍSKANIE ID BEZ PÁDU:

    // Súbor: ChatActivity.java -> Metóda: onCreate()
// 🛠️ KÓD PREČISTENÝ BEZ FIRESTORE_HELPERA:

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        findId();

        edt_message.setHint("or press finger for 3s to show voice input");

        //sender_id = getData(ChatActivity.this, "user_id", "");

        // Súbor: ChatActivity.java -> Metóda: onCreate()
        // 🛠️ VYMAŽ RIADOK: sender_id = getData(ChatActivity.this, "user_id", "");
        // 🛠️ A NAHRAĎ HO TÝMTO STOPERCENTNE BEZPEČNÝM RIADKOM:

        sender_id = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();


        // 🎙️ KĽÚČOVÝ FIX: Získame partner_id bezpečne aj z MATCH_ID, ak ostatné chýbajú!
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

        // ⏱️ POISTKA: Ak by bolo ID stále null, radšej zatvoríme okno, než aby spadla celá appka
        if (receiver_id == null || receiver_id.trim().isEmpty()) {
            Log.e("ChatActivity", "Chyba: receiver_id je null! Zatváram aktivitu pre zamedzenie pádu.");
            finish();
            return;
        }

        name = getIntent().getExtras().getString("name");
        txt_name.setText(name);

        // Súbor: ChatActivity.java -> Metóda: onCreate()
        Log.d("Chat_TTS", "Spúšťam čet: Moje ID (sender_id) = [" + sender_id + "] | ID partnera (receiver_id) = [" + receiver_id + "]");


        getUsersCall(back_btn);

        // Inicializácia rečového modulu
        tts = new android.speech.tts.TextToSpeech(this, status -> {
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                isTtsInitialized = true; // Hlas je pripravený!
                tts.setLanguage(Locale.US);
            }
        });

        // 🎙️ Požiadame o povolenie na mikrofón (ak ešte nie je udelené)
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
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
                    muteBeep(false); // 🔊 pre istotu
                    Log.e("Chat_STT", "Chyba: " + error);
                    // 🔄 AUTOMATICKÝ TICHÝ REŠTART PRI TICHU
                    if (isAutoVoiceActive) {
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            if (isAutoVoiceActive) startVoiceInput();
                        }, 1000);
                    }
                }

                @Override
                public void onResults(Bundle results) {
                    muteBeep(false); // 🔊
                    java.util.ArrayList<String> matches = results.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = matches.get(0);
                        String formattedText = formatSpokenPunctuation(spokenText);

                        if (!formattedText.trim().isEmpty()) {
                            insert_chat(edt_message, formattedText.trim());
                        }
                    }

                    // 🔄 AUTOMATICKÁ TICHÁ SLUČKA: Po úspešnom odoslaní počúvame znova
                    if (isAutoVoiceActive) {
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            if (isAutoVoiceActive) startVoiceInput();
                        }, 1000);
                    }
                }

                @Override
                public void onPartialResults(Bundle partialResults) {
                }

                @Override
                public void onEvent(int eventType, Bundle params) {
                }
            });
        }

        audioManager = (android.media.AudioManager) getSystemService(Context.AUDIO_SERVICE);

        // Inicializácia rečového modulu s progres listenerom
        tts = new android.speech.tts.TextToSpeech(this, status -> {
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                isTtsInitialized = true;
                tts.setLanguage(Locale.US);

                // 🎙️ Sledovanie konca reči pre automatický reštart mikrofónu
                tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {}

                    @Override
                    public void onDone(String utteranceId) {
                        if ("ChatActivityTTS".equals(utteranceId) && isAutoVoiceActive) {
                            runOnUiThread(() -> {
                                // ⏱️ Dohovoril -> stíšime médiá a znova počúvame
                                audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
                                startVoiceInput();
                            });
                        }
                    }

                    @Override
                    public void onError(String utteranceId) {
                        if (isAutoVoiceActive) {
                            runOnUiThread(() -> {
                                audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
                                startVoiceInput();
                            });
                        }
                    }
                });
            }
        });


    }


        // Súbor: ChatActivity.java -> Metóda: onResume()

    @Override
    protected void onResume() {
        super.onResume();
        saveData(this, "isChatOn", "1");
        isChatActivityActive = true;

        if (chatListener == null) {
            chatListener = com.ambitious.meetmeeplus.App.FirestoreHelper.listenForChat(sender_id, receiver_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<java.util.List<com.ambitious.meetmeeplus.Result.ChatResult>>() {

                @Override
                public void onSuccess(java.util.List<com.ambitious.meetmeeplus.Result.ChatResult> result) {
                    ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, result);
                    chatRecyclerView.setAdapter(adapter);
                    chatRecyclerView.setSelection(adapter.getCount() - 1);

                    int currentCount = result.size();
                    if (currentCount > 0) {
                        com.ambitious.meetmeeplus.Result.ChatResult lastMessage = result.get(currentCount - 1);

                        // ⏱️ Pre textovú kontrolu používame tvoj osvedčený lastMessageText
                        String msgText = lastMessage.getChatMessage();

                        if (lastMessageText.isEmpty()) {
                            lastMessageText = msgText != null ? msgText : "";
                        }
                        else if (msgText != null && !lastMessageText.equals(msgText)) {
                            lastMessageText = msgText;

                            // 🛠️ KĽÚČOVÝ FIX: Získame tvoje ID naživo priamo z FirebaseAuth pri príchode správy!
                            com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                            String myLiveUid = (currentUser != null) ? currentUser.getUid() : "";

                            if (lastMessage.getSenderId() != null && !myLiveUid.isEmpty()) {
                                // Prečítame iba ak poslal partner
                                if (!myLiveUid.equals(lastMessage.getSenderId())) {
                                    String cleanMessage = org.apache.commons.lang3.StringEscapeUtils.unescapeJava(msgText);
                                    speakText(cleanMessage);
                                }
                            }
                        }
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e("ChatActivity", "Chat listener error: " + errorMessage);
                }
            });
        }
    }




    // Súbor: ChatActivity.java -> Oprava životného cyklu pre zamedzenie pádov

    @Override
    protected void onPause() {
        stopUpdates();
        super.onPause();
        // 🛠️ VYMAZALI SME OTIADTO: saveData a isChatActivityActive = false!
        // Vďaka tomu zostane stav aktívny aj počas zobrazeného Google diktovania!
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 🎙️ Stav vypíname až keď aktivita naozaj nie je viditeľná na displeji
        saveData(this, "isChatOn", "0");
        isChatActivityActive = false;
    }

    @Override

    protected void onDestroy() {

        stopUpdates();

        super.onDestroy();

        saveData(this, "isChatOn", "0");

        isChatActivityActive = false;


        // Obnovíme hlasitosti ak boli stíšené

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

                startVoiceInput();
            } else {
                Toast.makeText(this, "Hands-free režim vypnutý.", Toast.LENGTH_SHORT).show();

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
}
