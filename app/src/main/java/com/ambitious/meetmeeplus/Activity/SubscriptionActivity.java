package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.PlanListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.SubscriptionResponse;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubscriptionActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView subscribe_plan_rv;
    private RelativeLayout rl_Loader;
    private String user_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);
        findId();
        user_id = getData(this, "user_id", "");
        getPlansCall(subscribe_plan_rv);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        subscribe_plan_rv = findViewById(R.id.subscribe_plan_rv);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }
    }

    private void getPlansCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_plans(user_id, "");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
//                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Gson gson = new Gson();
                            SubscriptionResponse subscriptionResponse = gson.fromJson(responseData, SubscriptionResponse.class);
                            LinearLayoutManager manager = new LinearLayoutManager(SubscriptionActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            subscribe_plan_rv.setLayoutManager(manager);
                            PlanListAdapter planListAdapter = new PlanListAdapter(SubscriptionActivity.this, subscriptionResponse.getResult());
                            subscribe_plan_rv.setAdapter(planListAdapter);
                        } else {
                            CustomSnakbar.showErrorSnakabar(SubscriptionActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(SubscriptionActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(SubscriptionActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}