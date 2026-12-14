package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SocialmediaActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private Button next_btn;
    private String user_id, type, mobile, password, user_image, gender, username, name, dob, address, latitude, longitude, state, about, looking_gender = "", looking_max_age = "", looking_min_age = "", email = "", cemail = "", facebook_link = "", twitter_link = "", insta_link = "", skype_link = "", telegram_link = "", register_id = "Not Found";
    private AppCompatEditText email_edittext, cemail_edittext, facebook_edittext, twitter_edittext, Instagram_edittext, Skype_edittext, Telegram_edittext;
    private RelativeLayout rl_Loader;
    private JSONObject object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_socialmedia);
        findId();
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
        password = getIntent().getExtras().getString("password");
        about = getIntent().getExtras().getString("about");
        looking_gender = getIntent().getExtras().getString("looking_gender");
        looking_max_age = getIntent().getExtras().getString("looking_max_age");
        looking_min_age = getIntent().getExtras().getString("looking_min_age");
        type = getIntent().getExtras().getString("type");
        if (type.equalsIgnoreCase("edit")) {
            try {

                object = new JSONObject(getIntent().getExtras().getString("object"));
                user_id = object.getString("user_id");
                email_edittext.setText(object.getString("email"));
                cemail_edittext.setText(object.getString("email"));
                facebook_edittext.setText(object.getString("facebook_link"));
                twitter_edittext.setText(object.getString("twitter_link"));
                Instagram_edittext.setText(object.getString("insta_link"));
                Skype_edittext.setText(object.getString("skype_link"));
                Telegram_edittext.setText(object.getString("telegram_link"));

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        Log.e("latitude", "---->" + latitude);
        Log.e("longitude", "---->" + longitude);
        getFirebaseToken();
    }

    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w("Error", "Fetching FCM registration token failed", task.getException());
                            return;
                        }
                        // Get new FCM registration token
                        register_id = task.getResult();
                        Log.e("Token", "" + register_id);
                    }
                });
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        next_btn = findViewById(R.id.next_btn);
        rl_Loader = findViewById(R.id.rl_Loader);

        email_edittext = findViewById(R.id.email_edittext);
        cemail_edittext = findViewById(R.id.cemail_edittext);
        facebook_edittext = findViewById(R.id.facebook_edittext);
        twitter_edittext = findViewById(R.id.twitter_edittext);
        Instagram_edittext = findViewById(R.id.Instagram_edittext);
        Skype_edittext = findViewById(R.id.Skype_edittext);
        Telegram_edittext = findViewById(R.id.Telegram_edittext);

        back_btn.setOnClickListener(this);
        next_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == next_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(email_edittext.getWindowToken(), 0);
            validate();
        }
    }

    private void validate() {
        email = email_edittext.getText().toString().trim();
        cemail = cemail_edittext.getText().toString().trim();
        facebook_link = facebook_edittext.getText().toString().trim();
        twitter_link = twitter_edittext.getText().toString().trim();
        insta_link = Instagram_edittext.getText().toString().trim();
        skype_link = Skype_edittext.getText().toString().trim();
        telegram_link = Telegram_edittext.getText().toString().trim();
        if (email.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, email_edittext, getString(R.string.enter_email_id));
        } else if (!isValidEmail(email)) {
            CustomSnakbar.showErrorSnakabar(this, email_edittext, getString(R.string.enter_email_vaildi_id));
        } else if (cemail.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, email_edittext, getString(R.string.enter_email_id));
        } else if (!isValidEmail(cemail)) {
            CustomSnakbar.showErrorSnakabar(this, email_edittext, getString(R.string.enter_email_vaildi_id));
        } else if (!email.equals(cemail)) {
            CustomSnakbar.showErrorSnakabar(this, email_edittext, getString(R.string.email_not_match));
        } else {
            if (type.equalsIgnoreCase("edit")) {
                if (user_image != null && user_image.startsWith("http")) {
                    updateCall1(email_edittext);
                } else if (user_image != null && !user_image.isEmpty() && new File(user_image).exists()) {
                    File file = new File(user_image);
                    RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
                    MultipartBody.Part part = MultipartBody.Part.createFormData("user_image", file.getName(), requestFile);
                    updateCall(email_edittext, part);
                } else {
                    updateCall1(email_edittext);
                }
            } else {
                if (user_image != null && !user_image.isEmpty() && new File(user_image).exists()) {
                    File file = new File(user_image);
                    RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
                    MultipartBody.Part part = MultipartBody.Part.createFormData("user_image", file.getName(), requestFile);
                    signupCall(email_edittext, part);
                } else {
                    signupCall1(email_edittext);
                }
            }
        }
    }

    public static boolean isValidEmail(String str) {
        boolean isValid = false;
        if (Build.VERSION.SDK_INT >= 8) {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(str).matches();
        }
        String expression = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
        CharSequence inputStr = str;
        Pattern pattern = Pattern.compile(expression);
        Matcher matcher = pattern.matcher(inputStr);
        if (matcher.matches()) {
            isValid = true;
        }
        return isValid;
    }

    private void updateCall(final View v, MultipartBody.Part part) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().update_profile(user_id, name, username, mobile, email, password, dob, gender, address, latitude, longitude, state, looking_gender, looking_min_age, looking_max_age, facebook_link, twitter_link, insta_link, skype_link, telegram_link, about, part);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            saveData(getApplicationContext(), "ldata", object + "");
                            saveData(getApplicationContext(), "user_id", "" + object.getString("user_id"));
                            Intent i = new Intent(SocialmediaActivity.this, StatusActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        } else {
                            CustomSnakbar.showErrorSnakabar(SocialmediaActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(SocialmediaActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(SocialmediaActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void updateCall1(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().update_profile(user_id, name, username, mobile, email, password, dob, gender, address, latitude, longitude, state, looking_gender, looking_min_age, looking_max_age, facebook_link, twitter_link, insta_link, skype_link, telegram_link, about);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            saveData(getApplicationContext(), "ldata", object + "");
                            saveData(getApplicationContext(), "user_id", "" + object.getString("user_id"));
                            Intent i = new Intent(SocialmediaActivity.this, StatusActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        } else {
                            CustomSnakbar.showErrorSnakabar(SocialmediaActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(SocialmediaActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(SocialmediaActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void signupCall(final View v, MultipartBody.Part part) {
        signupWithFirestore(v);
    }

    private void signupCall1(final View v) {
        signupWithFirestore(v);
    }

    private void signupWithFirestore(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        java.util.Map<String, Object> userMap = new java.util.HashMap<>();
        userMap.put("name", name != null ? name : "");
        userMap.put("username", username != null ? username : "");
        userMap.put("mobile", mobile != null ? mobile : "");
        userMap.put("email", email != null ? email : "");
        userMap.put("password", password != null ? password : "");
        userMap.put("dob", dob != null ? dob : "");
        userMap.put("gender", gender != null ? gender : "");
        userMap.put("address", address != null ? address : "");
        userMap.put("lat", latitude != null ? latitude : "");
        userMap.put("lng", longitude != null ? longitude : "");
        userMap.put("state", state != null ? state : "");
        userMap.put("looking_gender", looking_gender != null ? looking_gender : "");
        userMap.put("looking_min_age", looking_min_age != null ? looking_min_age : "");
        userMap.put("looking_max_age", looking_max_age != null ? looking_max_age : "");
        userMap.put("facebook_link", facebook_link != null ? facebook_link : "");
        userMap.put("twitter_link", twitter_link != null ? twitter_link : "");
        userMap.put("insta_link", insta_link != null ? insta_link : "");
        userMap.put("skype_link", skype_link != null ? skype_link : "");
        userMap.put("telegram_link", telegram_link != null ? telegram_link : "");
        userMap.put("bio", about != null ? about : "");
        userMap.put("register_id", register_id != null ? register_id : "");
        userMap.put("user_image", user_image != null ? user_image : "");

        com.ambitious.meetmeeplus.App.FirestoreHelper.signupUser(userMap, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    saveData(getApplicationContext(), "ldata", object.toString());
                    saveData(getApplicationContext(), "user_id", object.getString("user_id"));
                    Intent i = new Intent(SocialmediaActivity.this, StatusActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(SocialmediaActivity.this, v, errorMessage);
            }
        });
    }

}