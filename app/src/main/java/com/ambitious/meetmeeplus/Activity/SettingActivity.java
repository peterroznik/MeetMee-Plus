package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RelativeLayout rl_Loader, change_pass_layout, about_layout, term_layout, policy_layout, contact_layout, logout_layout, delete_layout, lyt_language, test_interests_btn, test_proximity_btn;
    //private ToggleButton toggleButton, switchtoggleButton;
    private ToggleButton toggleButton;
    private String user_id, notification;
    private String currentLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        findId();

        user_id = getData(this, "user_id", "");
        notification = getData(this, "notification", "");

        if (notification.equalsIgnoreCase("0")) {
            toggleButton.setChecked(true);
        } else {
            toggleButton.setChecked(false);
        }

        boolean isEdge = getData(this, "marker_style", "edge").equalsIgnoreCase("edge"); // ZMENENÉ TU!


        //  switchtoggleButton.setChecked(isEdge);

        //currentLanguage = getData(this, "lng", "en");
    }

    //DOČASNE ZAKOMENTOVANÉ PRE ZABRÁNENIE NEKONEČNEJ SĽUČKE [1]
   /* @Override
    protected void onResume() {
        super.onResume();
        String newLanguage = getData(this, "lng", "en");
        if (!newLanguage.equalsIgnoreCase(currentLanguage)) {
            currentLanguage = newLanguage;
            recreate();
        }
    }*/


    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        change_pass_layout = findViewById(R.id.change_pass_layout);
        about_layout = findViewById(R.id.about_layout);
        term_layout = findViewById(R.id.term_layout);
        policy_layout = findViewById(R.id.policy_layout);
        contact_layout = findViewById(R.id.contact_layout);
        logout_layout = findViewById(R.id.logout_layout);
        delete_layout = findViewById(R.id.delete_layout);
        toggleButton = findViewById(R.id.toggleButton);
        //switchtoggleButton = findViewById(R.id.switchtoggleButton);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
        change_pass_layout.setOnClickListener(this);
        about_layout.setOnClickListener(this);
        term_layout.setOnClickListener(this);
        policy_layout.setOnClickListener(this);
        contact_layout.setOnClickListener(this);
        logout_layout.setOnClickListener(this);
        delete_layout.setOnClickListener(this);

        lyt_language = findViewById(R.id.lyt_language);
        if (lyt_language != null) {
            lyt_language.setOnClickListener(this);
        }

        toggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    saveData(getApplicationContext(), "notification", "1");
                } else {
                    saveData(getApplicationContext(), "notification", "0");
                }
            }
        });

        /*
        switchtoggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveData(getApplicationContext(), "marker_style", b ? "edge" : "circle");
                Toast.makeText(getApplicationContext(),
                        "Zobrazenie nastavené na: " + (b ? "Hranaté" : "Okrúhle"),
                        Toast.LENGTH_SHORT).show();
            }
        });*/
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == lyt_language) {
            Intent intent = new Intent(SettingActivity.this, SelectLanguageActivity.class);

            intent.putExtra("from_settings", true); // ⬅️ Kľúčová zmena!

            startActivity(intent);

        } else if (view == change_pass_layout) {
            startActivity(new Intent(getApplicationContext(), ChangePasswordActivity.class));
        } else if (view == about_layout) {
            startActivity(new Intent(getApplicationContext(), WebViewActivity.class)
                    .putExtra("name", getResources().getString(R.string.about_us))
                    .putExtra("page_id", "about_us"));
        } else if (view == term_layout) {
            startActivity(new Intent(getApplicationContext(), WebViewActivity.class)
                    .putExtra("name", getResources().getString(R.string.terms_conditions1))
                    .putExtra("page_id", "terms"));
        } else if (view == policy_layout) {
            startActivity(new Intent(getApplicationContext(), WebViewActivity.class)
                    .putExtra("name", getResources().getString(R.string.privacy_policy))
                    .putExtra("page_id", "privacy"));
        } else if (view == contact_layout) {
            startActivity(new Intent(getApplicationContext(), ContactusActivity.class));
        } else if (view == logout_layout) {
            //rl_Loader.setVisibility(View.VISIBLE);
            Map<String, Object> updates = new HashMap<>();
            updates.put("is_online", false);

            com.ambitious.meetmeeplus.App.FirestoreHelper.updateProfile(user_id, updates, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    rl_Loader.setVisibility(View.GONE);
                    saveData(getApplicationContext(), "ldata", "");
                    saveData(getApplicationContext(), "user_id", "");
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onFailure(String errorMessage) {
                    rl_Loader.setVisibility(View.GONE);
                }
            });

            // 2. OKAMŽITE vymažeme lokálne relácie a presmerujeme na Login

            saveData(getApplicationContext(), "ldata", "");

            saveData(getApplicationContext(), "user_id", "");

            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(SettingActivity.this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();


        } else if (view == delete_layout) {
            deleteUserCall(about_layout);
        }
    }

    private void deleteUserCall(final View v) {
        // 1. Zobrazíme bezpečnostný potvrdzujúci dialóg
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(SettingActivity.this);
        builder.setTitle("Delete Account / Vymazať účet");
        builder.setMessage("Are you sure you want to delete your account? This action cannot be undone.");
        builder.setCancelable(true);

        builder.setPositiveButton("Yes, Delete.", (dialog, which) -> {
            if (rl_Loader != null) rl_Loader.setVisibility(View.VISIBLE);

            // 2. Najprv vymažeme používateľský dokument z Firestore kolekcie 'users' [1]
            com.ambitious.meetmeeplus.App.FirestoreHelper.deleteUser(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    // 3. Po úspešnom zmazaní z databázy vymažeme účet aj z Firebase Auth [1]
                    com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();

                    if (user != null) {
                        // KĽÚČOVÝ FIX: Použijeme modernú lambdu (task ->), čím sa vyhneme chýbajúcim importom!
                        user.delete().addOnCompleteListener(task -> {
                            if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);

                            if (task.isSuccessful()) {
                                // Účet bol úspešne zmazaný z Auth (redundantný druhý zápis Firestore delete sme odstránili) [1]
                                Intent intent = new Intent(SettingActivity.this, LoginActivity.class);

                                //intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                // PRIDANIE SPRÁVNYCH VLAJIEK PRE ÚPLNÉ VYMAZANIE MAPY Z PAMÄTE:

                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);


                                startActivity(intent);
                                finish();
                            } else {
                                // Ak nastane chyba (napr. Firebase vyžaduje čerstvé prihlásenie z bezpečnostných dôvodov)
                                Toast.makeText(SettingActivity.this, "Pre zmazanie účtu sa musíte najprv odhlásiť a znova prihlásiť.", Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                    com.ambitious.meetmeeplus.App.CustomSnakbar.showErrorSnakabar(SettingActivity.this, v, "Chyba databázy: " + errorMessage);
                }
            });
        });

        builder.setNegativeButton("Cancel / Zrušiť", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void openDonationPage() {
        // Replace this placeholder with your actual Stripe Payment Link or PayPal URL

        //String donationUrl = "https://YOUR_STRIPE_OR_PAYPAL_LINK";

        String donationUrl = "https://buy.stripe.com/28E6oG9gy1RU4Ds7Fw7wA00";

        try {
            // Open the secure Stripe-hosted page inside Chrome Custom Tabs for a premium experience
            androidx.browser.customtabs.CustomTabsIntent.Builder builder = new androidx.browser.customtabs.CustomTabsIntent.Builder();
            androidx.browser.customtabs.CustomTabsIntent customTabsIntent = builder.build();
            customTabsIntent.launchUrl(this, android.net.Uri.parse(donationUrl));
        } catch (Exception e) {
            // Fallback to standard system browser if Chrome is not installed
            android.content.Intent browserIntent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(donationUrl));
            startActivity(browserIntent);
        }
    }


}
