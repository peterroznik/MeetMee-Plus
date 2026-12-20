package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    private String username, password, lng, firebaseToken = "Not Found";
    private AppCompatEditText edt_email, edt_password;
    private AppCompatButton login_btn;
    private RelativeLayout rl_Loader;
    private AppCompatTextView txt_signup, txt_forgot;
    private LinearLayout lay_email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        findId();
        getFirebaseToken();
        lng = "en";

        //rl_Loader.setVisibility(View.GONE);
    }

    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.e("Error", "Fetching FCM registration token failed", task.getException());
                            return;
                        }
                        firebaseToken = task.getResult();
                    }
                });
    }

    private void findId() {
        edt_email = findViewById(R.id.edt_email);
        edt_password = findViewById(R.id.edt_password);
        login_btn = findViewById(R.id.login_btn);
        rl_Loader = findViewById(R.id.rl_Loader);
        lay_email = findViewById(R.id.lay_email);
        txt_signup = findViewById(R.id.txt_signup);
        txt_forgot = findViewById(R.id.txt_forgot);

        login_btn.setOnClickListener(this);
        txt_forgot.setOnClickListener(this);
        txt_signup.setOnClickListener(this);
    }


    @Override
    public void onClick(View view) {
        if (view == login_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edt_email.getWindowToken(), 0);
            validateData();
        } else if (view == txt_signup) {
            // Obnovené: Otvorí registráciu [1]
            Intent i = new Intent(getApplicationContext(), PersonalInformationActivity.class);
            i.putExtra("type", "add");
            startActivity(i);
        } else if (view == txt_forgot) {
            // Obnovené: Otvorí OTP [1]
            Intent i = new Intent(getApplicationContext(), OTPActivity.class);
            startActivity(i);
        }
    }


    private void validateData() {
        password = edt_password.getText().toString().trim();
        username = edt_email.getText().toString().trim();

        if (username.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_email, "Zadajte e-mailovú adresu");
        } else if (password.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_email, "Zadajte heslo");
        } else {
            loginCall(edt_email);
        }
    }

    private void loginCall(final View v) {
        //rl_Loader.setVisibility(View.GONE);
        com.ambitious.meetmeeplus.App.FirestoreHelper.loginUser(username, password, firebaseToken, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                //rl_Loader.setVisibility(View.GONE);
                try {
                    String uid = object.getString("user_id");
                    saveData(getApplicationContext(), "ldata", object.toString());
                    saveData(getApplicationContext(), "user_id", uid);

                    java.util.Map<String, Object> updates = new java.util.HashMap<>();
                    updates.put("is_online", true);

                    com.ambitious.meetmeeplus.App.FirestoreHelper.updateProfile(uid, updates, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }

                        @Override
                        public void onFailure(String errorMessage) {}
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override

            public void onFailure(String errorMessage) {

               /* if (rl_Loader != null) {

                    //rl_Loader.setVisibility(View.GONE); // Skryje loader pri neúspechu [1]

                }*/

                // Vypíše presný dôvod zlyhania priamo na obrazovku! [1]

                //Toast.makeText(LoginActivity.this, "Chyba prihlásenia: " + errorMessage, Toast.LENGTH_LONG).show();

            }

        });
    }


}
