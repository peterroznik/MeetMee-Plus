package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn, edit_img;
    private RelativeLayout rl_Loader;
    private String user_id;
    private AppCompatImageView user_image;
    private AppCompatTextView txt_username, txt_mobile, txt_address, txt_gender,txt_to_gender, txt_age, txt_about;
    private AppCompatImageView email_img, facebook_img, twitter_img, instagram_img, skype_img, telegram_img;
    private FrameLayout lay_main;
    private JSONObject object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);
        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        getProfileCall(edit_img);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        edit_img = findViewById(R.id.edit_img);
        lay_main = findViewById(R.id.lay_main);
        rl_Loader = findViewById(R.id.rl_Loader);

        email_img = findViewById(R.id.email_img);
        facebook_img = findViewById(R.id.facebook_img);
        twitter_img = findViewById(R.id.twitter_img);
        instagram_img = findViewById(R.id.instagram_img);
        skype_img = findViewById(R.id.skype_img);
        telegram_img = findViewById(R.id.telegram_img);

        user_image = findViewById(R.id.user_image);
        txt_username = findViewById(R.id.txt_username);
        txt_mobile = findViewById(R.id.txt_mobile);
        txt_address = findViewById(R.id.txt_address);
        txt_gender = findViewById(R.id.txt_gender);
        txt_to_gender = findViewById(R.id.txt_to_gender);
        txt_age = findViewById(R.id.txt_age);
        txt_about = findViewById(R.id.txt_about);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
        edit_img.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == edit_img) {
            startActivity(new Intent(getApplicationContext(), PersonalInformationActivity.class).putExtra("type", "edit"));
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
                        object = new JSONObject(responseData);
                       // System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Log.e("Get Profile", "---->Success");
                            lay_main.setVisibility(View.VISIBLE);
                            object = object.getJSONObject("result");

                            Glide.with(MyProfileActivity.this)
                                    .load(object.getString("user_image"))
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(user_image);

                            String dobArray[] = object.getString("dob").split("-");
                            int age = getAge(Integer.parseInt(dobArray[0]), Integer.parseInt(dobArray[1]), Integer.parseInt(dobArray[2]));

                            txt_username.setText(object.getString("name") + " (" + object.getString("username") + ")");
                            txt_mobile.setText(object.getString("mobile"));
                            txt_address.setText(object.getString("address"));
                            txt_gender.setText(object.getString("gender"));
                            txt_to_gender.setText(object.getString("looking_gender"));
                            txt_age.setText("" + age);
                            txt_about.setText(object.getString("bio"));

                            if (!object.getString("email").equalsIgnoreCase("")) {
                                email_img.setVisibility(View.VISIBLE);
                            }

                            if (!object.getString("facebook_link").equalsIgnoreCase("")) {
                                facebook_img.setVisibility(View.VISIBLE);
                            }

                            if (!object.getString("twitter_link").equalsIgnoreCase("")) {
                                twitter_img.setVisibility(View.VISIBLE);
                            }

                            if (!object.getString("insta_link").equalsIgnoreCase("")) {
                                instagram_img.setVisibility(View.VISIBLE);
                            }

                            if (!object.getString("skype_link").equalsIgnoreCase("")) {
                                skype_img.setVisibility(View.VISIBLE);
                            }

                            if (!object.getString("telegram_link").equalsIgnoreCase("")) {
                                telegram_img.setVisibility(View.VISIBLE);
                            }


                        } else {
                            CustomSnakbar.showErrorSnakabar(MyProfileActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(MyProfileActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(MyProfileActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public int getAge(int year, int month, int dayOfMonth) {
        return Period.between(
                LocalDate.of(year, month, dayOfMonth),
                LocalDate.now()
        ).getYears();
    }

}