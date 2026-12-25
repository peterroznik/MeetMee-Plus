package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;

import com.ambitious.meetmeeplus.R;

public class ConfirmActivity extends AppCompatActivity {
    private AppCompatButton ok_btn;

    // Pomocná metóda na zobrazenie výberu všetkých 10 jazykov

    private void showLanguageSelectionDialog() {

        // 1. Kompletná ponuka všetkých 10 jazykov [1]

        String[] languages = {

                "English (EN)",

                "Slovenčina (SK)",

                "Čeština (CS)",

                "Deutsch (DE)",

                "Español (ES)",

                "Français (FR)",

                "Italiano (IT)",

                "Polski (PL)",

                "Magyar (HU)",

                "Русский (RU)"

        };


        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);

        builder.setTitle("Select Language / Výber jazyka");

        builder.setCancelable(false); // Používateľ musí vybrať jednu z možností

        builder.setItems(languages, (dialog, which) -> {

            androidx.core.os.LocaleListCompat appLocale;


            // 2. Prepínanie podľa vybraného indexu (opravené ISO jazykové značky) [1]

            switch (which) {

                case 0: // English

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("en");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "en"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF


                    break;

                case 1: // Slovenčina

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("sk");

                    // Bezpečne načíta správny jazyk s automatickým fallbackom na EN [1]

                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "sk"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF


                    break;

                case 2: // Čeština

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("cs");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "cs"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 3: // Nemčina

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("de");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "de"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 4: // Španielčina

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("es");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "es"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 5: // Francúzština

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("fr");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "fr"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 6: // Taliančina (OPRAVENÉ) [1]

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("it");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "it"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 7: // Poľština (OPRAVENÉ) [1]

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("pl");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "pl"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 8: // Maďarčina (OPRAVENÉ) [1]

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("hu");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "hu"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 9: // Ruština (OPRAVENÉ) [1]

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("ru");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "ru"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

                case 10: // Ukrajinstina (OPRAVENÉ) [1]

                    appLocale = androidx.core.os.LocaleListCompat.forLanguageTags("uk");
                    com.ambitious.meetmeeplus.App.MySharedPref.saveData(this, "lng", "uk"); // 🛠️ ULOŽÍME AJ DO SHAREDPREF
                    break;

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
