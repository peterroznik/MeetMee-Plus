package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OTPActivity extends AppCompatActivity implements View.OnClickListener {

    private AppCompatButton otp_btn;
    private AppCompatEditText edt_email;
    private String email;
    private RelativeLayout rl_Loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otpactivity);
        findId();
    }

    private void findId() {
        otp_btn = findViewById(R.id.otp_btn);
        edt_email = findViewById(R.id.edt_email);
        rl_Loader = findViewById(R.id.rl_Loader);

        otp_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == otp_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edt_email.getWindowToken(), 0);
            validateData();
        }
    }

    private void validateData() {
        email = edt_email.getText().toString();
        if (email.equalsIgnoreCase("")) {
            CustomSnakbar.showSnakabar(OTPActivity.this, edt_email, getString(R.string.enter_email_id));
        } else {
            forgotPasswordCall(edt_email);
        }
    }

    private void forgotPasswordCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().forgot_password(email);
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
                            Toast.makeText(OTPActivity.this, "" + object.getString("result"), Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            CustomSnakbar.showErrorSnakabar(OTPActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(OTPActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(OTPActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}