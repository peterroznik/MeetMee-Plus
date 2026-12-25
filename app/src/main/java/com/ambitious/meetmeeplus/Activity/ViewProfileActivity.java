package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.Period;

public class ViewProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn, chat_btn; // edit_img je tu premenovaný na chat_btn!
    private RelativeLayout rl_Loader;
    private String current_user_id, target_user_id, target_user_name = "";
    private ImageView user_image;
    private TextView txt_username, txt_mobile, txt_city, txt_gender, txt_to_gender, txt_age, txt_about;
    private ImageView email_img, facebook_img, twitter_img, instagram_img, skype_img, telegram_img;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Použijeme skopírovaný vzhľad!
        setContentView(R.layout.activity_view_profile);
        findId();
        current_user_id = getData(this, "user_id", "");
        target_user_id = getIntent().getExtras().getString("user_id"); // Získame ID cudzieho profilu [1]
    }

    @Override
    protected void onResume() {
        super.onResume();
        getProfileCall(chat_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        chat_btn = findViewById(R.id.edit_img); // Má rovnaké ID (pravý horný roh), ale inú funkciu

        rl_Loader = findViewById(R.id.rl_Loader);

        email_img = findViewById(R.id.email_edittext);
        facebook_img = findViewById(R.id.facebook_edittext);
        twitter_img = findViewById(R.id.twitter_edittext);
        instagram_img = findViewById(R.id.Instagram_edittext);
        skype_img = findViewById(R.id.Skype_edittext);
        telegram_img = findViewById(R.id.Telegram_edittext);

        user_image = findViewById(R.id.user_image);
        txt_username = findViewById(R.id.txt_username);
        txt_mobile = findViewById(R.id.txt_mobile);
        txt_city = findViewById(R.id.city);

        //txtCity.setText(Object.optString("city", "No City"));

        txt_gender = findViewById(R.id.txt_gender);
        txt_to_gender = findViewById(R.id.txt_to_gender);
        txt_age = findViewById(R.id.txt_age);
        txt_about = findViewById(R.id.txt_about);

        if (back_btn != null) back_btn.setOnClickListener(this);
        if (chat_btn != null) {
            chat_btn.setOnClickListener(this);
            // Zmeníme ikonu ceruzky na tvoju četovaciu ikonu (alebo logo) [1]
            chat_btn.setImageResource(R.drawable.logo_1);
        }
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == chat_btn) {
            // Po stlačení pravého horného tlačidla spustíme priamy čet! [1]
            Intent intent = new Intent(ViewProfileActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", target_user_id);
            intent.putExtra("name", target_user_name);
            startActivity(intent);
        }
    }

    private void getProfileCall(final View v) {
        //if (rl_Loader != null) rl_Loader.setVisibility(View.VISIBLE);

        FirestoreHelper.getUserProfile(target_user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                try {


                    if (user_image != null) {
                        Glide.with(ViewProfileActivity.this)
                                .load(object.optString("user_image", ""))
                                .placeholder(R.drawable.ic_camera_3)
                                .into(user_image);
                    }

                    String dobStr = object.optString("dob", "");


                    if (dobStr.contains("-")) {
                        try {
                            String dobArray[] = dobStr.split("-");
                            if (dobArray.length == 3 && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                int age = getAge(Integer.parseInt(dobArray[0]), Integer.parseInt(dobArray[1]), Integer.parseInt(dobArray[2]));
                                if (txt_age != null) txt_age.setText("" + age);
                            } else {
                                if (txt_age != null) txt_age.setText("-");
                            }
                        } catch (Exception e) {
                            if (txt_age != null) txt_age.setText("-");
                        }
                    } else {
                        if (txt_age != null) txt_age.setText("-");
                    }

                    target_user_name = object.optString("name", "");

                    if (txt_city != null) {

                        txt_city.setText(object.optString("city", "No City"));

                    }


                    if (txt_username != null) txt_username.setText(target_user_name + " (" + object.optString("username", "") + ")");
                    if (txt_mobile != null) txt_mobile.setText(object.optString("mobile", ""));

                    if (txt_gender != null) txt_gender.setText(object.optString("gender", ""));
                    if (txt_to_gender != null) txt_to_gender.setText(object.optString("looking_gender", ""));
                    if (txt_about != null) txt_about.setText(object.optString("bio", ""));

                    if (email_img != null && !object.optString("email", "").isEmpty()) email_img.setVisibility(View.VISIBLE);
                    if (facebook_img != null && !object.optString("facebook_link", "").isEmpty()) facebook_img.setVisibility(View.VISIBLE);
                    if (twitter_img != null && !object.optString("twitter_link", "").isEmpty()) twitter_img.setVisibility(View.VISIBLE);
                    if (instagram_img != null && !object.optString("insta_link", "").isEmpty()) instagram_img.setVisibility(View.VISIBLE);
                    if (skype_img != null && !object.optString("skype_link", "").isEmpty()) skype_img.setVisibility(View.VISIBLE);
                    if (telegram_img != null && !object.optString("telegram_link", "").isEmpty()) telegram_img.setVisibility(View.VISIBLE);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(ViewProfileActivity.this, v, errorMessage);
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
