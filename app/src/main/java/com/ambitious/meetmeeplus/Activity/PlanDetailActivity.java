package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.SubscriptionResponse;
import com.ambitious.meetmeeplus.Result.SubscriptionResult;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlanDetailActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_notes;
    private String user_id, plan_id, lng, amount;
    private RelativeLayout rl_Loader;
    private TextView title_nam;
    private AppCompatTextView amount_tv, coins_tv, tv_details,txt_active;
    private LinearLayout lay_main;
    private AppCompatButton buy_now_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_detail);
        findId();
        plan_id = getIntent().getExtras().getString("plan_id");
        user_id = getData(this, "user_id", "");
        lng = getData(this, "lng", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        getPlansCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_notes = findViewById(R.id.rv_notes);
        rl_Loader = findViewById(R.id.rl_Loader);
        buy_now_btn = findViewById(R.id.buy_now_btn);

        amount_tv = findViewById(R.id.amount_tv);
        coins_tv = findViewById(R.id.coins_tv);
        tv_details = findViewById(R.id.tv_details);
        title_nam = findViewById(R.id.title_nam);
        lay_main = findViewById(R.id.lay_main);
        txt_active = findViewById(R.id.txt_active);

        back_btn.setOnClickListener(this);
        buy_now_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == buy_now_btn) {
            Intent intent = new Intent(PlanDetailActivity.this, PaymentActivity.class);
            intent.putExtra("plan_id", plan_id);
            intent.putExtra("amount", amount);
            startActivity(intent);
        }
    }

    private void getPlansCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_plans(user_id, plan_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                lay_main.setVisibility(View.VISIBLE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //   System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Gson gson = new Gson();
                            SubscriptionResponse subscriptionResponse = gson.fromJson(responseData, SubscriptionResponse.class);
                            SubscriptionResult data = subscriptionResponse.getResult().get(0);
                            amount = data.getPrice();

                            if (lng.equalsIgnoreCase("en")) {
                                title_nam.setText(data.getPlanTitle() + " Plan");
                                amount_tv.setText("€" + data.getPrice() + " /Month");
                                coins_tv.setText(data.getDescription());
                                tv_details.setText(Html.fromHtml(data.getDetails()));
                            } else {
                                title_nam.setText(data.getPlanTitleSk() + " Plán");
                                amount_tv.setText("€" + data.getPrice() + " /Mince");
                                coins_tv.setText(data.getDescriptionSk());
                                tv_details.setText(Html.fromHtml(data.getDetails()));
                            }
                            if (data.getIsSelected() == 1) {
                                buy_now_btn.setVisibility(View.GONE);
                                txt_active.setVisibility(View.VISIBLE);
                            } else {
                                buy_now_btn.setVisibility(View.VISIBLE);
                                txt_active.setVisibility(View.GONE);
                            }
                            if (data.getPlanTitle().equals("Free")){
                                buy_now_btn.setVisibility(View.GONE);
                            }
                        } else {
                            CustomSnakbar.showErrorSnakabar(PlanDetailActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(PlanDetailActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(PlanDetailActivity.this, v, getString(R.string.connection_error));
            }
        });
    }


}