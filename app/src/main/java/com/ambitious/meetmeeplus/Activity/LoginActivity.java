package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.rilixtech.widget.countrycodepicker.Country;
import com.rilixtech.widget.countrycodepicker.CountryCodePicker;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    private CountryCodePicker ccp;
    private String username, password, lng, phone_code, firebaseToken = "Not Found";
    private AppCompatEditText edt_mobile, edt_email, edt_password;
    private AppCompatButton login_btn;
    private RelativeLayout rl_Loader;
    private AppCompatTextView txt_signup, txt_forgot;
    private Switch switchBt;
    private LinearLayout lay_email, lay_mobile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        findId();
        getFirebaseToken();
        lng = "en";
        phone_code = ccp.getSelectedCountryCode();
        ccp.registerPhoneNumberTextView(edt_mobile);
        ccp.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected(Country selectedCountry) {
                phone_code = selectedCountry.getPhoneCode();
            }
        });

        if (!switchBt.isChecked()){
            edt_mobile.setText(getData(LoginActivity.this, "mobile", ""));
        }

        switchBt.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    lay_mobile.setVisibility(View.GONE);
                    lay_email.setVisibility(View.VISIBLE);
                } else {
                    lay_mobile.setVisibility(View.VISIBLE);
                    lay_email.setVisibility(View.GONE);
                }
            }
        });

    }

    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.e("Error", "Fetching FCM registration token failed", task.getException());
                            return;
                        }
                        // Get new FCM registration token
                        firebaseToken = task.getResult();
                        Log.e("Token", "" + firebaseToken);
                    }
                });
    }

    private void findId() {
        ccp = (CountryCodePicker) findViewById(R.id.ccp);
        edt_mobile = findViewById(R.id.edt_mobile);
        edt_email = findViewById(R.id.edt_email);
        edt_password = findViewById(R.id.edt_password);
        login_btn = findViewById(R.id.login_btn);

        rl_Loader = findViewById(R.id.rl_Loader);

        lay_email = findViewById(R.id.lay_email);
        lay_mobile = findViewById(R.id.lay_mobile);

        txt_signup = findViewById(R.id.txt_signup);
        txt_forgot = findViewById(R.id.txt_forgot);
        switchBt = findViewById(R.id.switchBt);

        login_btn.setOnClickListener(this);
        txt_forgot.setOnClickListener(this);
        txt_signup.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == login_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edt_mobile.getWindowToken(), 0);
            validateData();
        } else if (view == txt_signup) {
            Intent i = new Intent(getApplicationContext(), PersonalInformationActivity.class);
            i.putExtra("type", "add");
            startActivity(i);
        } else if (view == txt_forgot) {
            Intent i = new Intent(getApplicationContext(), OTPActivity.class);
            startActivity(i);
        }
    }

    private void validateData() {
        password = edt_password.getText().toString();
        if (!switchBt.isChecked()) {
            username = edt_mobile.getText().toString();
        } else {
            username = edt_email.getText().toString();
        }
        if (username.equalsIgnoreCase("")) {
            if (!switchBt.isChecked()) {
                CustomSnakbar.showErrorSnakabar(this, edt_mobile, getString(R.string.enter_mobile_number));
            } else {
                CustomSnakbar.showErrorSnakabar(this, edt_mobile, getString(R.string.enter_email_id));
            }
        } else if (password.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_mobile, getString(R.string.enter_password));
        } else {
            if (!switchBt.isChecked()) {
                saveData(LoginActivity.this, "mobile", username);
                username = phone_code + "-" + username;
            }
            loginCall(edt_mobile);
        }
    }

    private void loginCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().login(username, password, firebaseToken, lng);
        call.enqueue(new Callback<ResponseBody>() {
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
                            Log.e("Login", "---->Success");
                            saveData(getApplicationContext(), "ldata", object + "");
                            saveData(getApplicationContext(), "user_id", object.getString("user_id"));
                            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            CustomSnakbar.showErrorSnakabar(LoginActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(LoginActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(LoginActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}