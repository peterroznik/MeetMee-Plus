package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.ChatListAdapter;
import com.ambitious.meetmeeplus.Adapter.RecentChatListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.ConversationResponse;
import com.ambitious.meetmeeplus.Response.UsersResponse;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private RecyclerView recent_rv, chats_rv;
    private RelativeLayout rl_Loader;
    private String user_id;
    private LinearLayout lay_not;
    private Double latitude, longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
           // Log.e("latitude", "--->" + latitude);
           // Log.e("longitude", "--->" + longitude);

           // Log.e("latitude", "--->" + String.format("%.5f", latitude));
           // Log.e("longitude", "--->" + String.format("%.5f", longitude));
            getUsersCall(back_btn);
        } else {
            track.showSettingsAlert();
        }

    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);

        recent_rv = findViewById(R.id.recent_rv);
        chats_rv = findViewById(R.id.chats_rv);
        lay_not = findViewById(R.id.lay_not);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }
    }

    private void getUsersCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_recent_matchs(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude), ".300");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
//                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        // System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Log.e("Get Users", "---->Success");
                            Gson gson = new Gson();
                            UsersResponse usersResponse = gson.fromJson(responseData, UsersResponse.class);
                            List<UsersResult> list = usersResponse.getResult();
                            LinearLayoutManager manager = new LinearLayoutManager(HistoryActivity.this);
                            manager.setOrientation(LinearLayoutManager.HORIZONTAL);
                            recent_rv.setLayoutManager(manager);
                            RecentChatListAdapter recentChatListAdapter = new RecentChatListAdapter(HistoryActivity.this, list);
                            recent_rv.setAdapter(recentChatListAdapter);
                        } else {
                            CustomSnakbar.showErrorSnakabar(HistoryActivity.this, v, object.getString("result"));
                        }
                        getConversationCall(v);
                    } else {
                        CustomSnakbar.showSnakabar(HistoryActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HistoryActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void getConversationCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_conversation(user_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Log.e("Get Conversation", "---->Success");
                            Gson gson = new Gson();
                            ConversationResponse conversationResponse = gson.fromJson(responseData, ConversationResponse.class);
                            LinearLayoutManager manager = new LinearLayoutManager(HistoryActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            chats_rv.setLayoutManager(manager);
                            ChatListAdapter chatListAdapter = new ChatListAdapter(HistoryActivity.this, conversationResponse.getResult());
                            chats_rv.setAdapter(chatListAdapter);
                            chats_rv.setVisibility(View.VISIBLE);
                            lay_not.setVisibility(View.GONE);
                        } else {
                            //CustomSnakbar.showErrorSnakabar(HistoryActivity.this, v, object.getString("result"));
                            lay_not.setVisibility(View.VISIBLE);
                            chats_rv.setVisibility(View.GONE);
                        }

                    } else {
                        CustomSnakbar.showSnakabar(HistoryActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HistoryActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}