package com.ambitious.meetmeeplus.Activity;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.StatusListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ViewProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private LinearLayout lyt, layoutBottomSheet;
    private BottomSheetBehavior sheetBehavior;
    private String user_id, user_name = "";
    private RelativeLayout rl_Loader;
    private FrameLayout lay_main;
    private AppCompatImageView chat_img, user_image, email_img, facebook_img, twitter_img, instagram_img, skype_img, telegram_img;
    private AppCompatTextView txt_name, txt_age, txt_distance, txt_bio;
    private RecyclerView rv_status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_profile);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {

            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));

        }


        findId();
        user_id = getIntent().getExtras().getString("user_id");
        getProfileCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        lyt = findViewById(R.id.lyt);
        layoutBottomSheet = findViewById(R.id.bottom_sheet);

        rl_Loader = findViewById(R.id.rl_Loader);
        lay_main = findViewById(R.id.lay_main);
        user_image = findViewById(R.id.user_image);
        chat_img = findViewById(R.id.chat_img);

        email_img = findViewById(R.id.email_img);
        facebook_img = findViewById(R.id.facebook_img);
        twitter_img = findViewById(R.id.twitter_img);
        instagram_img = findViewById(R.id.instagram_img);
        skype_img = findViewById(R.id.skype_img);
        telegram_img = findViewById(R.id.telegram_img);

        txt_name = findViewById(R.id.txt_name);
        txt_age = findViewById(R.id.txt_age);
        txt_distance = findViewById(R.id.txt_distance);
        txt_bio = findViewById(R.id.txt_bio);
        rv_status = findViewById(R.id.rv_status);

        sheetBehavior = BottomSheetBehavior.from(layoutBottomSheet);
        sheetBehavior.setDraggable(true);

        back_btn.setOnClickListener(this);
        lyt.setOnClickListener(this);
        chat_img.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == lyt) {
            toggleBottomSheet();
        } else if (view == chat_img) {
            Intent intent = new Intent(ViewProfileActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", user_id);
            intent.putExtra("name", user_name);
            startActivity(intent);
        }
    }

    public void toggleBottomSheet() {
        // sheetBehavior.setDraggable(true);
        if (sheetBehavior.getState() != BottomSheetBehavior.STATE_EXPANDED) {
            sheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            // btnBottomSheet.setText("Close sheet");
        } else {
            sheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            // btnBottomSheet.setText("Expand sheet");
        }
    }

    private void getProfileCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        com.ambitious.meetmeeplus.App.FirestoreHelper.getUserProfile(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    lay_main.setVisibility(View.VISIBLE);

                    Glide.with(ViewProfileActivity.this)
                            .load(object.optString("user_image", ""))
                            .placeholder(R.drawable.ic_camera_3)
                            .into(user_image);

                    String dobStr = object.optString("dob", "");
                    if (dobStr.contains("-")) {
                        try {
                            String dobArray[] = dobStr.split("-");
                            if (dobArray.length == 3 && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                int age = getAge(Integer.parseInt(dobArray[0]), Integer.parseInt(dobArray[1]), Integer.parseInt(dobArray[2]));
                                txt_age.setText("" + age);
                            } else {
                                txt_age.setText("-");
                            }
                        } catch (Exception e) {
                            txt_age.setText("-");
                        }
                    } else {
                        txt_age.setText("-");
                    }

                    user_name = object.optString("name", "");
                    txt_name.setText(user_name + " (" + object.optString("username", "") + ")");
                    txt_bio.setText(object.optString("bio", ""));

                    if (!object.optString("email", "").isEmpty()) email_img.setVisibility(View.VISIBLE);
                    if (!object.optString("facebook_link", "").isEmpty()) facebook_img.setVisibility(View.VISIBLE);
                    if (!object.optString("twitter_link", "").isEmpty()) twitter_img.setVisibility(View.VISIBLE);
                    if (!object.optString("insta_link", "").isEmpty()) instagram_img.setVisibility(View.VISIBLE);
                    if (!object.optString("skype_link", "").isEmpty()) skype_img.setVisibility(View.VISIBLE);
                    if (!object.optString("telegram_link", "").isEmpty()) telegram_img.setVisibility(View.VISIBLE);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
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