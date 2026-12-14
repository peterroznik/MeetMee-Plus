package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.UserListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.UsersResponse;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_user;
    private String user_id;
    private RelativeLayout rl_Loader;
    private Double latitude, longitude;
    private int distance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);
        findId();
        user_id = getData(this, "user_id", "");
        distance= Integer.parseInt(getIntent().getExtras().getString("distance"));
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            getUsersCall(rv_user);
        }
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_user = findViewById(R.id.rv_user);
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
        com.ambitious.meetmeeplus.App.FirestoreHelper.getUsersList(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<java.util.List<com.ambitious.meetmeeplus.Result.UsersResult>>() {
            @Override
            public void onSuccess(java.util.List<com.ambitious.meetmeeplus.Result.UsersResult> resultList) {
                rl_Loader.setVisibility(View.GONE);
                LinearLayoutManager manager = new LinearLayoutManager(UserListActivity.this);
                manager.setOrientation(LinearLayoutManager.VERTICAL);
                rv_user.setLayoutManager(manager);
                UserListAdapter userListAdapter = new UserListAdapter(UserListActivity.this, resultList);
                rv_user.setAdapter(userListAdapter);
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(UserListActivity.this, v, errorMessage);
            }
        });
    }

}