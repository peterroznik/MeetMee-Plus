package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.Adapter.StatusListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShowStatusActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private TextView edit_tv;
    private RelativeLayout rl_Loader;
    private String user_id;
    private RecyclerView rv_status;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_status);
        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        getProfileCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        edit_tv = findViewById(R.id.edit_tv);
        rl_Loader = findViewById(R.id.rl_Loader);
        rv_status = findViewById(R.id.rv_status);

        back_btn.setOnClickListener(this);
        edit_tv.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == edit_tv) {
            startActivity(new Intent(getApplicationContext(), CategoryListActivity.class).putExtra("type","old"));
        }
    }

    private void getProfileCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_profile(user_id);
        call.enqueue(new Callback<ResponseBody>() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                      //  System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            JSONArray array = object.getJSONArray("questionsGroup");
                            LinearLayoutManager manager = new LinearLayoutManager(ShowStatusActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            rv_status.setLayoutManager(manager);
                            StatusListAdapter userListAdapter = new StatusListAdapter(ShowStatusActivity.this, array);
                            rv_status.setAdapter(userListAdapter);
                        } else {
                            CustomSnakbar.showErrorSnakabar(ShowStatusActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(ShowStatusActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(ShowStatusActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}