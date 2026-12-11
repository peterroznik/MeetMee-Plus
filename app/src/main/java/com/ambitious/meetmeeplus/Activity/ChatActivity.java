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
    private boolean isTimerRunning = false;
    private Timer timer;
    private int size = 0;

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
        getChat(back_btn);
    }

    @Override
    protected void onResume() {
        super.onResume();
        saveData(this, "isChatOn", "1");
        if (!isTimerRunning) {
            CustomTimerTast task = new CustomTimerTast(this);
            isTimerRunning = true;
            timer = new Timer();
            timer.scheduleAtFixedRate(task, 2000, 1000);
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
        if (isTimerRunning) {
            timer.cancel();
            timer = null;
            isTimerRunning = false;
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

    public class CustomTimerTast extends TimerTask {
        Context context;

        public CustomTimerTast(Context context) {
            this.context = context;
        }

        @Override
        public void run() {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    LongOperation task = new LongOperation();
                    task.execute();
                }
            }).start();
        }
    }

    private final class LongOperation extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... params) {
            getChat(edt_message);
            return "Executed";
        }

        @Override
        protected void onPostExecute(String result) {

        }

    }

    private void getChat(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().getChat(sender_id, receiver_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        if (object.getString("status").equals("1")) {
                            Log.e("get Chat", "---->Success");
                            Gson gson = new Gson();
                            ChatResponse requestListResponse = gson.fromJson(responseData, ChatResponse.class);
                            if (requestListResponse.getResult().size() > 0) {
                                if (requestListResponse.getResult().size() > size) {
                                    size = requestListResponse.getResult().size();
                                    ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, requestListResponse.getResult());
                                    chatRecyclerView.setAdapter(adapter);
                                    adapter.notifyDataSetChanged();
                                } else if (requestListResponse.getResult().size() < size) {
                                    size = requestListResponse.getResult().size();
                                    ChatLVAdapter adapter = new ChatLVAdapter(ChatActivity.this, requestListResponse.getResult());
                                    chatRecyclerView.setAdapter(adapter);
                                    adapter.notifyDataSetChanged();
                                }
                            } else {

                            }
                        } else {
                            Log.e("Error", "0--" + responseData);
                        }
                    } else {
                        //CustomSnakbar.showSnakabar(ChatActivity.this, v, "Fail");
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                // CustomSnakbar.showSnakabar(ChatActivity.this, v, "Please Check Internet Connection");
            }
        });
    }

    private void getUsersCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_users("", receiver_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        if (object.getString("status").equals("1")) {
                            Gson gson = new Gson();
                            UsersResponse usersResponse = gson.fromJson(responseData, UsersResponse.class);
                            UsersResult data = usersResponse.getResult().get(0);

                            txt_name.setText(""+data.getName());
                            txt_age.setText(""+data.getAge()+" Years");

                            Glide.with(ChatActivity.this)
                                    .load(data.getUserImage())
                                    .placeholder(R.drawable.logo_1)
                                    .into(profile_image);

                            lay_user.setVisibility(View.VISIBLE);

                        } else {
                            Log.e("Error", "0--" + responseData);
                        }
                    } else {
                        //CustomSnakbar.showSnakabar(ChatActivity.this, v, "Fail");
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                // CustomSnakbar.showSnakabar(ChatActivity.this, v, "Please Check Internet Connection");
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
        Call<ResponseBody> call = AppConfig.loadInterface().insertChat(sender_id, receiver_id, message, "text");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Chat Response :---> " + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            Log.e("Insert Chat", "---->Success");
                        } else {
                            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(edt_message.getWindowToken(), 0);
                            CustomSnakbar.showErrorSnakabar(ChatActivity.this, v, "" + object.getString("result"));
                        }

                    } else {
//                        CustomSnakbar.showSnakabar(ChatActivity.this, v, "Fail");
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
//                CustomSnakbar.showSnakabar(ChatActivity.this, v, "Please Check Internet Connection");
            }
        });
    }
}