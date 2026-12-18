package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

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

            saveData(CookiesActivity.this, "onboarding_completed", "true");

            // OPRAVA: Smerujeme priamo do LoginActivity! [1]
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        });

        reject_btn = findViewById(R.id.reject_btn);
        reject_btn.setOnClickListener(view -> {
            reject_btn.setAlpha((float) 1.0);

            // OPRAVA: Aj pri odmietnutí ideme do LoginActivity (alebo zatvoríme appku, podľa tvojej voľby) [1]
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
