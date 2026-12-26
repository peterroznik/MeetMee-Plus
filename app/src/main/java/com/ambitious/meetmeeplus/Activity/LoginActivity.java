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
    protected void onCreate(Bundle savedInstanceState) { // Opravené z java.lang.Void na void

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        findId();

        // Zafixovanie šírky pre tablety a skladacie telefóny

        View mainContainer = findViewById(R.id.main_container);

        if (mainContainer != null) {

            int screenWidthDp = getResources().getConfiguration().screenWidthDp;

            if (screenWidthDp >= 600) { // Hranica pre veľké obrazovky

                float density = getResources().getDisplayMetrics().density;

                mainContainer.getLayoutParams().width = (int) (450 * density);

                mainContainer.requestLayout();

            }

        }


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

            // Otvorí dialóg na bezpečné resetovanie hesla cez Firebase Auth [2]

            showForgotPasswordDialog();

        }

    }


    private void validateData() {
        password = edt_password.getText().toString().trim();
        username = edt_email.getText().toString().trim();

        // Pomocný výpis do konzoly Logcat (Hľadaj tag "LOGIN_DEBUG")

        Log.d("LOGIN_DEBUG", "Odosielam -> Email: '" + username + "' | Heslo: '" + password + "'");


        if (username.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_email, "Zadajte e-mailovú adresu");
        } else if (password.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_email, "Zadajte heslo");
        } else {

            if (rl_Loader != null) rl_Loader.setVisibility(View.VISIBLE); // Zobrazíme loader

            loginCall(edt_email);
        }
    }

    private void loginCall(final View v) {

        // 1. Zobrazíme loader pred odoslaním požiadavky

        if (rl_Loader != null) {

            rl_Loader.setVisibility(View.VISIBLE);

        }


        com.ambitious.meetmeeplus.App.FirestoreHelper.loginUser(username, password, firebaseToken, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {

            @Override

            public void onSuccess(JSONObject object) {

                // 2. Skryjeme loader pri úspechu

                if (rl_Loader != null) {

                    rl_Loader.setVisibility(View.GONE);

                }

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

                        public void onFailure(String errorMessage) {

                            Toast.makeText(LoginActivity.this, "Chyba profilu: " + errorMessage, Toast.LENGTH_LONG).show();

                        }

                    });

                } catch (JSONException e) {

                    e.printStackTrace();

                }

            }


            @Override

            public void onFailure(String errorMessage) {

                // 3. Skryjeme loader pri chybe

                if (rl_Loader != null) {

                    rl_Loader.setVisibility(View.GONE);

                }

                // 4. Zobrazíme presnú chybovú hlášku z databázy na obrazovku!

                Toast.makeText(LoginActivity.this, "Chyba prihlásenia: " + errorMessage, Toast.LENGTH_LONG).show();

            }

        });

    }


    private void showForgotPasswordDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Password");
        builder.setMessage("Enter your email address to receive a password reset link:");

        // Programmatically create the input field
        final AppCompatEditText input = new AppCompatEditText(this);
        input.setHint("Your registration email");
        input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        // Add visual padding around the input field
        float density = getResources().getDisplayMetrics().density;
        int padding = (int) (20 * density);
        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        container.addView(input);
        container.setPadding(padding, padding / 2, padding, padding / 2);
        builder.setView(container);

        builder.setPositiveButton("Send Link", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please enter your email address!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Native Firebase Authentication password reset [2]
            com.google.firebase.auth.FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "Password reset email sent successfully!", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }


}
