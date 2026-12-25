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
        // --- AUTOMATICKÝ DIALÓG PRE VÝBER JAZYKA PRI ŠTARTE ---
        // Zobrazí sa iba vtedy, ak používateľ ešte nemá vybraný žiadny jazyk
        /*
        String currentLocale = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();
        if (currentLocale.isEmpty()) {
            showLanguageSelectionDialog();
        }
*/
        // SPUSTÍME VÝBER JAZYKA VŽDY PRE JEDNODUCHÉ TESTOVANIE:

        //showLanguageSelectionDialog();

        if (com.ambitious.meetmeeplus.util.FeatureFlags.ENABLE_CONFIRM_COMPOSE.get()) {
            com.ambitious.meetmeeplus.ui.confirm.ConfirmScreenKt.setConfirmContent(this, () -> {
                startActivity(new Intent(getApplicationContext(), CookiesActivity.class));
                finish();
            });
        } else {
            setContentView(R.layout.activity_confirm);

            ok_btn = findViewById(R.id.ok_btn);
            ok_btn.setOnClickListener(view -> {
                startActivity(new Intent(getApplicationContext(), CookiesActivity.class));
                finish();
            });
        }
    }

    // Pomocná metóda na zobrazenie výberu všetkých 6 jazykov
    private void showLanguageSelectionDialog() {
        // 1. Pridáme všetky preklady do ponuky dialógu [1]
        String[] languages = {
                "English (EN)",
                "Slovenčina (SK)",
                "Čeština (CS)",
                "Deutsch (DE)",
                "Español (ES)",
                "Français (FR)"
        };

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Language / Výber jazyka");
        builder.setCancelable(false); // Používateľ musí vybrať jednu z možností
        builder.setItems(languages, (dialog, which) -> {
            androidx.core.os.LocaleListCompat appLocale;

            // 2. Správne prepnutie podľa kliknutého riadku (index 'which') [1]
            switch (which) {
                case 0: // English
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("en");
                    break;
                /*case 1: // Slovenčina
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("sk");
                    break;
                case 2: // Čeština
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("cs");
                    break;
                case 3: // Nemčina
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("de");
                    break;
                case 4: // Španielčina
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("es");
                    break;
                case 5: // Francúzština
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("fr");
                    break;*/
                default:
                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("en");
                    break;
            }

            // Systémový zápis voľby do AndroidX (uloží si to natrvalo!) [1]
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale);
        });
        builder.show();
    }


}
