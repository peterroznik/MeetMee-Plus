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
import android.widget.Toast;

import com.ambitious.meetmeeplus.Adapter.ChatLVAdapter;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.ChatResult;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.ListenerRegistration;

import org.apache.commons.lang3.StringEscapeUtils;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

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

    private FirestoreHelper firestoreHelper;

    private int previousMessageCount = -1; // Sleduje počet správ v čate

    private android.speech.tts.TextToSpeech tts;

    private ImageView btn_mute;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firestoreHelper = new FirestoreHelper();
        setContentView(R.layout.activity_chat);
        findId();

        edt_message.setHint("or press finger for 3s to show voice input");


        sender_id = getData(ChatActivity.this, "user_id", "");

        //receiver_id = getIntent().getExtras().getString("receiver_id");
        // Skúsime najprv partner_id [1]

        receiver_id = getIntent().getStringExtra("partner_id");

        // Ak je null, použijeme záložný receiver_id [1]

        if (receiver_id == null) {

            receiver_id = getIntent().getStringExtra("receiver_id");

        }



        name = getIntent().getExtras().getString("name");
        txt_name.setText(name);
        getUsersCall(back_btn);
    }

    @Override
    protected void onResume() {
        super.onResume();
        saveData(this, "isChatOn", "1");

        if (chatListener == null) {
            chatListener = com.ambitious.meetmeeplus.App.FirestoreHelper.listenForChat(sender_id, receiver_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<java.util.List<com.ambitious.meetmeeplus.Result.ChatResult>>() {
                @Override
                public void onSuccess(java.util.List<com.ambitious.meetmeeplus.Result.ChatResult> result) {
                    ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, result);
                    chatRecyclerView.setAdapter(adapter);
                    chatRecyclerView.setSelection(adapter.getCount() - 1);

                    // 🛠️ HLASOVÉ PREČÍTANIE NOVEJ PRICHÁDZAJÚCEJ SPRÁVY [1.1.2]
                    int currentCount = result.size();
                    if (previousMessageCount != -1 && currentCount > previousMessageCount) {
                        com.ambitious.meetmeeplus.Result.ChatResult lastMessage = result.get(currentCount - 1);

                        // Správu prečítame iba vtedy, ak ju poslal partner (nie my sami) [1.1.2]
                        if (lastMessage != null && !sender_id.equals(lastMessage.getSenderId())) {
                            speakText(lastMessage.getChatMessage());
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

        // 🛠️ OPRAVA: Bezpečné vypnutie hlasového motora pri zatvorení četu [1]
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
        saveData(this, "isChatOn", "0");
    }


    @Override
    protected void onPause() {
        stopUpdates();
        super.onPause();
        saveData(this, "isChatOn", "0");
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

        btn_mute = findViewById(R.id.btn_mute);
        if (btn_mute != null) btn_mute.setOnClickListener(this);
        updateMuteUi();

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
        // Dlhým stlačením na pole písania správy spustíš diktovanie hlasom!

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
        } else if (view == btn_mute) {
        boolean enabled = getData(this, "voice_enabled", "1").equals("1");
        saveData(this, "voice_enabled", enabled ? "0" : "1"); // prepnutie stavu [2]
        updateMuteUi();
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

        if (!getData(this, "voice_enabled", "1").equals("1")) return; // Ak je stíšené, ticho mlč! [2]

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

    private void startVoiceInput() {
        Intent intent = new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault());
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak your message now...");

        try {
            startActivityForResult(intent, 150); // Request kód 150 pre rozpoznanie reči
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "Speech recognition is not supported on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 150 && resultCode == RESULT_OK && data != null) {
            // Získame zoznam možných prekladov reči
            java.util.ArrayList<String> result = data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String spokenText = result.get(0); // Prvý výsledok v zozname je najpresnejší

                // 🛠️ Zapíšeme prečítaný text priamo do poľa pre správu!
                edt_message.setText(spokenText);
            }
        }
    }
    private void updateMuteUi() {
        boolean enabled = getData(this, "voice_enabled", "1").equals("1");
        if (btn_mute != null) {
            btn_mute.setColorFilter(enabled ? android.graphics.Color.GREEN : android.graphics.Color.RED);
            btn_mute.setImageResource(enabled ? android.R.drawable.ic_lock_silent_mode_off : android.R.drawable.ic_lock_silent_mode);
        }
    }


}
