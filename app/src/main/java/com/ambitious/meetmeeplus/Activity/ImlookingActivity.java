package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.rizlee.rangeseekbar.RangeSeekBar;

import org.json.JSONException;
import org.json.JSONObject;

public class ImlookingActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private AppCompatButton next_btn;
    private LinearLayout male_lyt, female_lyt, trans_lyt;
    private AppCompatImageView trans_img, female_img, male_img;
    private AppCompatTextView trans_tv, female_tv, male_tv;
    private RangeSeekBar rangeSeekBar;
    private String type, mobile, password, user_image, gender, username, name, dob, address, latitude, longitude, state, about, looking_gender = "", looking_max_age = "", looking_min_age = "";
    private JSONObject object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imlooking);
        findId();

        rangeSeekBar.setRange(18, 60, 1);

        mobile = getIntent().getExtras().getString("mobile");
        user_image = getIntent().getExtras().getString("user_image");
        gender = getIntent().getExtras().getString("gender");
        username = getIntent().getExtras().getString("username");
        name = getIntent().getExtras().getString("name");
        dob = getIntent().getExtras().getString("dob");
        address = getIntent().getExtras().getString("address");
        latitude = getIntent().getExtras().getString("latitude");
        longitude = getIntent().getExtras().getString("longitude");
        state = getIntent().getExtras().getString("state");
        about = getIntent().getExtras().getString("about");
        password = getIntent().getExtras().getString("password");
        type = getIntent().getExtras().getString("type");

        if (type.equalsIgnoreCase("edit")) {
            try {
                object = new JSONObject(getIntent().getExtras().getString("object"));

                looking_gender = object.getString("looking_gender");
                if (looking_gender.equalsIgnoreCase("Male")) {
                    loadGender(1);
                } else if (looking_gender.equalsIgnoreCase("Female")) {
                    loadGender(2);
                } else {
                    loadGender(3);
                }

                int min_age = Integer.parseInt(object.getString("looking_min_age"));
                int max_age = Integer.parseInt(object.getString("looking_max_age"));



                rangeSeekBar.setCurrentValues(min_age, max_age);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }else {
            rangeSeekBar.setCurrentValues(18, 25);
        }

//        Log.e("latitude", "---->" + latitude);
//        Log.e("longitude", "---->" + longitude);

    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        next_btn = findViewById(R.id.next_btn);

        male_lyt = findViewById(R.id.male_lyt);
        female_lyt = findViewById(R.id.female_lyt);
        trans_lyt = findViewById(R.id.trans_lyt);

        trans_img = findViewById(R.id.trans_img);
        female_img = findViewById(R.id.female_img);
        male_img = findViewById(R.id.male_img);

        trans_tv = findViewById(R.id.trans_tv);
        female_tv = findViewById(R.id.female_tv);
        male_tv = findViewById(R.id.male_tv);

        rangeSeekBar = findViewById(R.id.rangeSeekBar);

        back_btn.setOnClickListener(this);
        next_btn.setOnClickListener(this);

        male_lyt.setOnClickListener(this);
        female_lyt.setOnClickListener(this);
        trans_lyt.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == next_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(trans_img.getWindowToken(), 0);
            validate();
        } else if (view == male_lyt) {
            loadGender(1);
        } else if (view == female_lyt) {
            loadGender(2);
        } else if (view == trans_lyt) {
            loadGender(3);
        }
    }

    private void validate() {
        float leftValue = rangeSeekBar.getCurrentValues().getLeftValue();
        float rightValue = rangeSeekBar.getCurrentValues().getRightValue();
        int min_age = (int) leftValue;
        int max_age = (int) rightValue;
        looking_min_age = "" + min_age;
        looking_max_age = "" + max_age;

        if (gender.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, female_img, getString(R.string.select_gender));
        } else {
            Intent i = new Intent(this, SocialmediaActivity.class);
            i.putExtra("mobile", mobile);
            i.putExtra("user_image", user_image);
            i.putExtra("gender", gender);
            i.putExtra("username", username);
            i.putExtra("name", name);
            i.putExtra("dob", dob);
            i.putExtra("address", address);
            i.putExtra("latitude", "" + latitude);
            i.putExtra("longitude", "" + longitude);
            i.putExtra("state", state);
            i.putExtra("password", password);
            i.putExtra("about", about);
            i.putExtra("looking_gender", looking_gender);
            i.putExtra("looking_min_age", looking_min_age);
            i.putExtra("looking_max_age", looking_max_age);
            i.putExtra("type", type);
            i.putExtra("object", ""+object);
            startActivity(i);
        }


    }

    private void loadGender(int gen) {
        if (gen == 1) {

            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));

            male_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            female_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            trans_tv.setTextColor(getResources().getColor(R.color.colorBlack));

            looking_gender = "Male";
        } else if (gen == 2) {
            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));

            male_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            female_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            trans_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            looking_gender = "Female";
        } else if (gen == 3) {
            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));

            male_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            female_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            trans_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            looking_gender = "Trans";
        }
    }
}