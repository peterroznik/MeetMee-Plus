package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.Config.BASE_URL;
import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;
import android.widget.ToggleButton;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;

    private RelativeLayout rl_Loader, change_pass_layout, about_layout, term_layout, policy_layout, contact_layout, logout_layout, delete_layout, lyt_language;

    private ToggleButton toggleButton, switchtoggleButton;
    private String user_id, notification;
    //private LinearLayout lyt_language;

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

        boolean isEdge = getData(this, "marker_style", "circle").equalsIgnoreCase("edge");
        switchtoggleButton.setChecked(isEdge);
    }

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
        switchtoggleButton = findViewById(R.id.switchtoggleButton);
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

        switchtoggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveData(getApplicationContext(), "marker_style", b ? "edge" : "circle");
                Toast.makeText(getApplicationContext(),
                        "Zobrazenie nastavené na: " + (b ? "Hranaté" : "Okrúhle"),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == lyt_language) {
            Intent intent = new Intent(SettingActivity.this, SelectLanguageActivity.class);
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

            rl_Loader.setVisibility(View.VISIBLE);


            java.util.Map<String, Object> updates = new java.util.HashMap<>();

            updates.put("is_online", false);


            com.ambitious.meetmeeplus.App.FirestoreHelper.updateProfile(user_id, updates, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {

                @Override

                public void onSuccess(Void result) {

                    rl_Loader.setVisibility(View.GONE);



                    // Vymažeme dáta presne tak, ako v tvojom funkčnom tlačidle [1]

                    saveData(getApplicationContext(), "ldata", "");

                    saveData(getApplicationContext(), "user_id", "");


                    // Odhlásime z Firebase Auth

                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut();


                    // OPRAVA: Ideme PRIAMO na LoginActivity ako pri tvojom funkčnom tlačidle! [1]

                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);

                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);

                    finish();

                }


                @Override

                public void onFailure(String errorMessage) {

                    rl_Loader.setVisibility(View.GONE);

                }

            });
        } else if (view == delete_layout) {
            deleteUserCall(about_layout);
        }
    }

    private void deleteUserCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().delete_user(user_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        if (object.getString("status").equals("1")) {
                            Toast.makeText(SettingActivity.this, getResources().getString(R.string.str_success), Toast.LENGTH_SHORT).show();
                            saveData(getApplicationContext(), "ldata", null);
                            saveData(getApplicationContext(), "user_id", null);

                            // OPRAVA: Aj vymazanie účtu ťa pošle na SplashActivity pre čistý reštart [1]
                            Intent intent = new Intent(getApplicationContext(), SplashActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            CustomSnakbar.showSnakabar(SettingActivity.this, v, "" + object.getString("result"));
                        }
                    } else {
                        CustomSnakbar.showSnakabar(SettingActivity.this, v, getString(R.string.str_fail));
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(SettingActivity.this, v, getString(R.string.connection_error));
            }
        });
    }
}
