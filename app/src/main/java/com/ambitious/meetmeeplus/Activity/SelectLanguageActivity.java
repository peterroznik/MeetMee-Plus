package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.os.LocaleListCompat;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.ambitious.meetmeeplus.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class SelectLanguageActivity extends AppCompatActivity implements View.OnClickListener {
    private Spinner language_spinner;
    private ArrayList<String> language_nameList, lan_nameList;
    private String language_name;
    private AppCompatButton continue_btn;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_language);
        findId();

        final boolean fromSettings = getIntent().getBooleanExtra("from_settings", false);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {}

                    @Override
                    public void onDone(String utteranceId) {
                        if ("welcome_speech".equals(utteranceId) && fromSettings) {
                            // Až keď dohovorí, zmeníme jazyk a zatvoríme (pre Settings)
                            runOnUiThread(() -> applyLocaleAndExit(true));
                        }
                    }

                    @Override
                    public void onError(String utteranceId) {
                        if (fromSettings) {
                            runOnUiThread(() -> applyLocaleAndExit(true));
                        }
                    }
                });
            }
        });

        language_nameList = new ArrayList<>();
        lan_nameList = new ArrayList<>();
        language_nameList.addAll(Arrays.asList(LanguageConfig.NAMES));
        lan_nameList.addAll(Arrays.asList(LanguageConfig.CODES));

        String savedLng = getData(this, "lng", "en").toLowerCase();
        int savedPosition = 0;
        for (int i = 0; i < lan_nameList.size(); i++) {
            if (lan_nameList.get(i).equalsIgnoreCase(savedLng)) {
                savedPosition = i;
                break;
            }
        }

        final ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<>(this, R.layout.spinner_layout, language_nameList);
        spinnerArrayAdapter.setDropDownViewResource(R.layout.spinner_layout);
        language_spinner.setAdapter(spinnerArrayAdapter);
        language_spinner.setSelection(savedPosition);

        language_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            private boolean isFirstSelection = true;

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isFirstSelection) {
                    isFirstSelection = false;
                    return;
                }

                language_name = language_nameList.get(position);
                String langCode = lan_nameList.get(position).toLowerCase();

                // Uložíme IBA kód, zatiaľ nereštartujeme aktivitu!
                saveData(SelectLanguageActivity.this, "lng", langCode);

                // Prehráme hlas (žiadna rekreácia ho teraz neusekne)
                speakWelcome(langCode);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
    }

    private void speakWelcome(String langCode) {
        if (tts == null) return;

        Locale locale;
        String welcomeText;

        switch (langCode) {
            case "sk":
                locale = new Locale("sk", "SK");
                welcomeText = "Ahoj! Vítam ťa v aplikácii MeetMee-Plus.";
                break;
            case "cs":
                locale = new Locale("cs", "CZ");
                welcomeText = "Ahoj! Vítám tě v aplikaci MeetMee-Plus.";
                break;
            case "en":
                locale = Locale.US; // Explicitne priradené pre stabilnú EN
                welcomeText = "Hello! Welcome to the MeetMee-Plus app.";
                break;
            case "de":
                locale = Locale.GERMAN;
                welcomeText = "Hallo! Willkommen in der MeetMee-Plus App.";
                break;
            case "es":
                locale = new Locale("es", "ES");
                welcomeText = "¡Hola! Bienvenido a la aplicación MeetMee-Plus.";
                break;
            case "fr":
                locale = Locale.FRENCH;
                welcomeText = "Salut! Bienvenue dans l'application MeetMee-Plus.";
                break;
            case "it":
                locale = Locale.ITALIAN;
                welcomeText = "Ciao! Benvenuto nell'app MeetMee-Plus.";
                break;
            case "pl":
                locale = new Locale("pl", "PL");
                welcomeText = "Cześć! Witamy w aplikacji MeetMee-Plus.";
                break;
            case "hu":
                locale = new Locale("hu", "HU");
                welcomeText = "Szia! Üdvözöllek a MeetMee-Plus alkalmazásban.";
                break;
            case "ru":
                locale = new Locale("ru", "RU");
                welcomeText = "Привет! Добро пожаловать в приложение MeetMee-Plus.";
                break;
            case "uk":
                locale = new Locale("uk", "UA");
                welcomeText = "Привіт! Ласкаво просимо в додаток MeetMee-Plus.";
                break;
            default:
                locale = Locale.US;
                welcomeText = "Hello! Welcome to the MeetMee-Plus app.";
                break;
        }

        int result = tts.setLanguage(locale);
        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.speak(welcomeText, TextToSpeech.QUEUE_FLUSH, null, "welcome_speech");
        }
    }

    // Pomocná funkcia na finálne nastavenie jazyka systému
    private void applyLocaleAndExit(boolean exitImmediately) {
        String langCode = getData(this, "lng", "en").toLowerCase();
        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(appLocale);

        if (exitImmediately) {
            finish();
        }
    }

    private void findId() {
        continue_btn = findViewById(R.id.continue_btn);
        language_spinner = findViewById(R.id.language_spinner);
        continue_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == continue_btn) {
            // Používateľ klikol na pokračovať - teraz bezpečne zmeníme systémový jazyk a prejdeme ďalej
            boolean fromSettings = getIntent().getBooleanExtra("from_settings", false);
            applyLocaleAndExit(!fromSettings);

            if (!fromSettings) {
                startActivity(new Intent(SelectLanguageActivity.this, LoginActivity.class));
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
