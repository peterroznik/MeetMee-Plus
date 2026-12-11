package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageButton;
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

public class ChangePasswordActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private AppCompatEditText edt_old_pass, edt_pass, edt_cpass;
    private String user_id, old_pass, password, cpassword;
    private AppCompatButton submit_btn;
    private RelativeLayout rl_Loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chnage_password);
        findId();
        user_id = getData(this, "user_id", "");
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        submit_btn = findViewById(R.id.submit_btn);
        rl_Loader = findViewById(R.id.rl_Loader);

        edt_old_pass = findViewById(R.id.edt_old_pass);
        edt_pass = findViewById(R.id.edt_pass);
        edt_cpass = findViewById(R.id.edt_cpass);

        back_btn.setOnClickListener(this);
        submit_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == submit_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(back_btn.getWindowToken(), 0);
            validateData();
        }
    }

    private void validateData() {
        old_pass = edt_old_pass.getText().toString();
        password = edt_pass.getText().toString();
        cpassword = edt_cpass.getText().toString();
        if (old_pass.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_old_pass, getString(R.string.enter_old_password));
        } else if (password.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_old_pass, getString(R.string.enter_password));
        } else if (cpassword.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_old_pass, getString(R.string.enter_password));
        } else if (!cpassword.equalsIgnoreCase(password)) {
            CustomSnakbar.showErrorSnakabar(this, edt_old_pass, getString(R.string.wrong_password));
        } else {
            changePasswordCall(edt_cpass);
        }
    }

    private void changePasswordCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().change_password(user_id, old_pass, password);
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
                            Log.e("Change Password", "---->Success");
                            Toast.makeText(ChangePasswordActivity.this, getResources().getString(R.string.str_sucess), Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            CustomSnakbar.showSnakabar(ChangePasswordActivity.this, v, ""+object.getString("result"));
                        }
                    } else {
                        CustomSnakbar.showSnakabar(ChangePasswordActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(ChangePasswordActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}