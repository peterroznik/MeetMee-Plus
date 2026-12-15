package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.ambitious.meetmeeplus.R;

public class StatusActivity extends AppCompatActivity implements View.OnClickListener {

    private Button start_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);
        findId();
    }

    private void findId() {
        start_btn = findViewById(R.id.start_btn);

        start_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == start_btn) {
            // Otvorí výber kategórií pre nového používateľa (typ "new")
            Intent intent = new Intent(getApplicationContext(), CategoryListActivity.class);
            intent.putExtra("type", "new");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }
}
