package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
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

    private int previousMessageCount = -1; // Sleduje počet správ v čate

    // 🎙️ Globálna statická premenná (Sleduje, či je čet otvorený)
    public static boolean isChatActivityActive = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        findId();
        sender_id = getData(ChatActivity.this, "user_id", "");
        receiver_id = getIntent().getExtras().getString("receiver_id");
        name = getIntent().getExtras().getString("name");
        txt_name.setText(name);
        getUsersCall(back_btn);

        // 🎙️ KROK 1: Spustenie rečového modulu (kompatibilné s Huawei aj Samsungom!)
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                isTtsInitialized = true; // Modul je úspešne pripravený!
                tts.setLanguage(Locale.US);
                Log.d("ChatActivity_TTS", "=== INICIALIZÁCIA ÚSPEŠNÁ ===");
            } else {
                Log.e("ChatActivity_TTS", "=== INICIALIZÁCIA ZLYHALA! Status: " + status);
            }
        });

        /*
        // 🔬 DOČASNÝ TEST: Počkáme 4 sekundy od štartu četu a vyskúšame niečo prečítať!
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            speakText("Hello, this is a test!");
        }, 4000);   */


    }

    @Override
    protected void onResume() {
        super.onResume();
        saveData(this, "isChatOn", "1");
        isChatActivityActive = true; // 🎙️ Sme aktívni v čate!

        if (chatListener == null) {
            chatListener = com.ambitious.meetmeeplus.App.FirestoreHelper.listenForChat(sender_id, receiver_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<java.util.List<com.ambitious.meetmeeplus.Result.ChatResult>>() {

                @Override
                public void onSuccess(java.util.List<com.ambitious.meetmeeplus.Result.ChatResult> result) {
                    ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, result);
                    chatRecyclerView.setAdapter(adapter);
                    chatRecyclerView.setSelection(adapter.getCount() - 1);

                    // 🎙️ KROK 3: Hlasové prečítanie novej prichádzajúcej správy od partnera
                    int currentCount = result.size();
                    if (previousMessageCount != -1 && currentCount > previousMessageCount) {
                        com.ambitious.meetmeeplus.Result.ChatResult lastMessage = result.get(currentCount - 1);

                        if (lastMessage != null && lastMessage.getSenderId() != null) {
                            // Správu prečítame iba vtedy, ak ju poslal partner (nie my sami)
                            if (sender_id != null && !sender_id.equals(lastMessage.getSenderId())) {
                                speakText(lastMessage.getChatMessage());
                            }
                        }
                    }
                    previousMessageCount = currentCount; // Aktualizujeme počet správ
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e("ChatActivity", "Chat listener error: " + errorMessage);
                }
            });
        }
    }


    @Override

    protected void onDestroy() {

        stopUpdates();

        super.onDestroy();

        saveData(this, "isChatOn", "0");

        isChatActivityActive = false; // 🎙️ Opustili sme čet

    }



    @Override

    protected void onPause() {

        stopUpdates();

        super.onPause();

        saveData(this, "isChatOn", "0");

        isChatActivityActive = false; // 🎙️ Opustili sme čet

    }


    @Override
    protected void onStop() {
        super.onStop();
        saveData(this, "isChatOn", "0");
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
            startVoiceInput();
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

    private void speakText(String text) {
        if (!getData(this, "voice_enabled", "1").equals("1") || text == null) return;

        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (tts == null) return;

            // Ochrana na asynchrónny štart reči
            if (!isTtsInitialized) {
                if (ttsRetryCount < 3) {
                    ttsRetryCount++;
                    Log.w("ChatActivity_TTS", "Rečový modul nie je pripravený, čakám na štart (pokus " + ttsRetryCount + ")...");
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        speakText(text);
                    }, 1500);
                } else {
                    ttsRetryCount = 0;
                }
                return;
            }
            ttsRetryCount = 0;

            String langCode = getData(this, "lng", "en").trim().toLowerCase();
            Locale locale = getLocaleForCode(langCode);
            Log.d("ChatActivity_TTS", "Načítaný jazyk z pamäte: " + langCode + " | Nastavujem locale: " + locale);

            int result = tts.setLanguage(locale);
            if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("ChatActivity_TTS", "Hlasový balík pre " + langCode + " chýba, prepínam na Locale.US");
                tts.setLanguage(Locale.US);
            }

            tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "ChatActivityTTS");
        });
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

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        // Načítame vybraný jazyk z pamäte
        String langCode = getData(this, "lng", "en").trim().toLowerCase();
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, langCode);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langCode);
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true);

        // 🛠️ KĽÚČOVÝ FIX pre automatické čiarky, otázniky a bodky (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.putExtra("android.speech.extra.ENABLE_FORMATTING", "android.speech.extra.FORMATTING_OPTIMIZE_QUALITY");
        }

        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your message now...");

        try {
            startActivityForResult(intent, 150); // Request kód 150
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "Speech recognition is not supported on this device.", Toast.LENGTH_SHORT).show();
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

                // 🎙️ AUTOMATICKÉ ODOSLANIE: Hneď odošleme text správy do Firestore bez klikania na šípku!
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


}
