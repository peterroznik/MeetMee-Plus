package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;

import com.ambitious.meetmeeplus.R;

public class CookiesActivity extends AppCompatActivity {
    private AppCompatButton accept_btn, reject_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cookies);
        accept_btn = findViewById(R.id.accept_btn);
        accept_btn.setOnClickListener(view -> {
            accept_btn.setAlpha((float) 1.0);
            startActivity(new Intent(getApplicationContext(), SelectLanguageActivity.class));
            finish();
            //LoginActivity

        });
        reject_btn = findViewById(R.id.reject_btn);
        reject_btn.setOnClickListener(view -> {
            //LoginActivity
            reject_btn.setAlpha((float) 1.0);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}