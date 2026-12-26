package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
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
import java.util.Arrays;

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

        language_nameList.addAll(Arrays.asList(LanguageConfig.NAMES));
        lan_nameList.addAll(Arrays.asList(LanguageConfig.CODES));

        // 1. Zistíme index aktuálne uloženého jazyka pre správne predvolenie Spinnera
        String savedLng = getData(this, "lng", "en").toLowerCase();
        int savedPosition = 0;
        for (int i = 0; i < lan_nameList.size(); i++) {
            if (lan_nameList.get(i).equalsIgnoreCase(savedLng)) {
                savedPosition = i;
                break;
            }
        }

        final boolean fromSettings = getIntent().getBooleanExtra("from_settings", false);

        final ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, R.layout.spinner_layout, language_nameList);
        spinnerArrayAdapter.setDropDownViewResource(R.layout.spinner_layout);
        language_spinner.setAdapter(spinnerArrayAdapter);
        language_spinner.setSelection(savedPosition); // Nastavenie reálne uloženého jazyka

        language_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private boolean isFirstSelection = true;

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isFirstSelection) {
                    isFirstSelection = false;
                    return; // Ignorujeme automatické prvé volanie pri inicializácii
                }

                language_name = language_nameList.get(position);
                String langCode = lan_nameList.get(position).toLowerCase();
                saveData(SelectLanguageActivity.this, "lng", langCode);

                // Zmena jazyka systému
                androidx.core.os.LocaleListCompat appLocale = androidx.core.os.LocaleListCompat.forLanguageTags(langCode);
                androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale);

                if (fromSettings) {
                    // Ak sme prišli z nastavení, zmení sa okamžite kliknutím a zatvorí sa aktivita!
                    finish();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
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
            if (getIntent().getBooleanExtra("from_settings", false)) {
                finish();
            } else {
                startActivity(new Intent(SelectLanguageActivity.this, LoginActivity.class));
                finish();
            }
        }
    }
}
