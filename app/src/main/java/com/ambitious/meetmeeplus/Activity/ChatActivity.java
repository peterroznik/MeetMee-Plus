package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.ChatLVAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.ChatResponse;
import com.ambitious.meetmeeplus.Response.UsersResponse;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import org.apache.commons.lang3.StringEscapeUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private String name, sender_id, receiver_id;
    private AppCompatTextView txt_name, txt_age;
    private CircleImageView profile_image;
    private ListView chatRecyclerView;
    private AppCompatEditText edt_message;
    private RelativeLayout lay_user;
    private AppCompatImageView img_send;
    private com.google.firebase.firestore.ListenerRegistration chatListener;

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
                    adapter.notifyDataSetChanged();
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
}