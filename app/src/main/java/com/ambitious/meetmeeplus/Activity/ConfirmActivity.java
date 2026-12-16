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
        String currentLocale = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();
        if (currentLocale.isEmpty()) {
            showLanguageSelectionDialog();
        }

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

    // Pomocná metóda na zobrazenie výberu jazyka
    private void showLanguageSelectionDialog() {
        String[] languages = {"English (EN)", "Slovenčina (SK)"};
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Language / Zvoľte jazyk");
        builder.setCancelable(false); // Používateľ musí vybrať jednu z možností
        builder.setItems(languages, (dialog, which) -> {
            androidx.core.os.LocaleListCompat appLocale;
            if (which == 0) {
                // Prepne do angličtiny ("en")
                appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("en");
            } else {
                // Prepne do slovenčiny ("sk")
                appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("sk");
            }
            // Systémový zápis voľby do AndroidX (uloží si to natrvalo!)
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale);
        });
        builder.show();
    }

}
