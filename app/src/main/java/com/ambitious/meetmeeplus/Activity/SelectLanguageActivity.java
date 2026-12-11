package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.ambitious.meetmeeplus.R;

import java.util.ArrayList;

public class SelectLanguageActivity extends AppCompatActivity implements View.OnClickListener {
    private Spinner language_spinner;
    private ArrayList<String> language_nameList, lan_nameList;
    private String language_name;
    private AppCompatButton continue_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_language);
        findId();

        language_nameList = new ArrayList<>();
        lan_nameList = new ArrayList<>();
        language_nameList.add("English");
        lan_nameList.add("en");
        language_nameList.add("Slovak");
        lan_nameList.add("sk");

        saveData(SelectLanguageActivity.this, "lng", lan_nameList.get(0));

        final ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, R.layout.spinner_layout, language_nameList) {
            @Override
            public boolean isEnabled(int position) {
                return true;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);

                return view;
            }
        };
        spinnerArrayAdapter.setDropDownViewResource(R.layout.spinner_layout);
        language_spinner.setAdapter(spinnerArrayAdapter);
        language_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                //
                language_name = language_nameList.get(position);
                Log.e("language_name", language_name);
                saveData(SelectLanguageActivity.this, "lng", lan_nameList.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    private void findId() {
        continue_btn = findViewById(R.id.continue_btn);
        language_spinner = findViewById(R.id.language_spinner);

        continue_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == continue_btn) {
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
        }
    }
}