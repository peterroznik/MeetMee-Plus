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

public class ContactusActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private AppCompatEditText edt_ttl, edt_message;
    private AppCompatButton submit_btn;
    private String user_id, tittle, message;
    private RelativeLayout rl_Loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contactus);
        findId();
        user_id = getData(this, "user_id", "");
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        submit_btn = findViewById(R.id.submit_btn);
        rl_Loader = findViewById(R.id.rl_Loader);

        edt_ttl = findViewById(R.id.edt_ttl);
        edt_message = findViewById(R.id.edt_message);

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
        tittle = edt_ttl.getText().toString();
        message = edt_message.getText().toString();
        if (tittle.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_message, getString(R.string.enter_ttl));
        } else if (message.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_message, getString(R.string.enter_message));
        } else {
            contactUsCall(edt_message);
        }
    }


    private void contactUsCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);
        com.ambitious.meetmeeplus.App.FirestoreHelper.contactUs(user_id, tittle, message, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                rl_Loader.setVisibility(View.GONE);
                Toast.makeText(ContactusActivity.this, getResources().getString(R.string.str_success), Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(ContactusActivity.this, v, errorMessage);
            }
        });
    }

}