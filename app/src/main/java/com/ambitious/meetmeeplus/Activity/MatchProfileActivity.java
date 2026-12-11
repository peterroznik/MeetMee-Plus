package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.Config.IMAGE_BASE_URL;
import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MatchProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private AppCompatTextView skip_tv, view_profile_text,tv_congratulation,details_tv2;
    private AppCompatButton Send_message_btn, match_btn;
    private RelativeLayout rl_Loader, lay_main;
    private String user_id, user_name, parent_id;
    private CircleImageView match_partner_image, user_profile_image1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_profile);
        findId();
        user_id = getData(this, "user_id", "");
        parent_id = getIntent().getExtras().getString("parent_id");
        getMatchCall(match_btn);
    }

    private void findId() {
        skip_tv = findViewById(R.id.skip_tv);
        Send_message_btn = findViewById(R.id.Send_message_btn);
        view_profile_text = findViewById(R.id.view_profile_text);
        rl_Loader = findViewById(R.id.rl_Loader);
        lay_main = findViewById(R.id.lay_main);
        match_btn = findViewById(R.id.match_btn);
        match_partner_image = findViewById(R.id.match_partner_image);
        user_profile_image1 = findViewById(R.id.user_profile_image1);
        tv_congratulation = findViewById(R.id.tv_congratulation);
        details_tv2 = findViewById(R.id.details_tv2);

        skip_tv.setOnClickListener(this);
        Send_message_btn.setOnClickListener(this);
        view_profile_text.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == skip_tv) {
            finish();
        } else if (view == Send_message_btn) {
            Intent intent = new Intent(MatchProfileActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", parent_id);
            intent.putExtra("name", user_name);
            startActivity(intent);
        } else if (view == view_profile_text) {
            startActivity(new Intent(getApplicationContext(), ViewProfileActivity.class).putExtra("user_id", parent_id));
        }
    }

    private void getMatchCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_match_percent(user_id, parent_id);
        call.enqueue(new Callback<ResponseBody>() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            lay_main.setVisibility(View.VISIBLE);
                            Log.e("Get Match", "---->Success");
                            object = object.getJSONObject("result");

                            Glide.with(MatchProfileActivity.this)
                                    .load(IMAGE_BASE_URL + "" + object.getJSONObject("user").getString("user_image"))
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(match_partner_image);

                            Glide.with(MatchProfileActivity.this)
                                    .load(IMAGE_BASE_URL + "" + object.getJSONObject("parent").getString("user_image"))
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(user_profile_image1);

                            user_name = object.getJSONObject("parent").getString("name");

                            match_btn.setText(object.getString("percent") + "" + getResources().getString(R.string.str_matcjh));

                            if (object.getString("percent").equals("0")){
                                tv_congratulation.setText(getResources().getString(R.string.str_oppss));
                                details_tv2.setText(getResources().getString(R.string.not_matched));
                            }else {
                                tv_congratulation.setText(getResources().getString(R.string.congratulations));
                                details_tv2.setText(getResources().getString(R.string.do_not_waste_time_and_start_a_conversation_with_each_other_hurry_up));
                            }

                        } else {
                            CustomSnakbar.showErrorSnakabar(MatchProfileActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(MatchProfileActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(MatchProfileActivity.this, v, getString(R.string.connection_error));
            }
        });
    }
}