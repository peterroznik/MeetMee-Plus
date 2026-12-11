package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;

import com.ambitious.meetmeeplus.R;

public class ConfirmActivity extends AppCompatActivity {
    private AppCompatButton ok_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm);
        ok_btn = findViewById(R.id.ok_btn);
        ok_btn.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), CookiesActivity.class));  //LoginActivity
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }



}