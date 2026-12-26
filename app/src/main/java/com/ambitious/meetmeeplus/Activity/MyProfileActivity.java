package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;

public class MyProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn, edit_img;
    private RelativeLayout rl_Loader;
    private String user_id;
    private ImageView user_image;
    private TextView txt_username, txt_mobile, txt_city, txt_gender, txt_to_gender, txt_age, txt_about;
    // Zmeň AppCompatImageView na ImageView:
    private ImageView email_img, facebook_img, twitter_img, instagram_img, skype_img, telegram_img;

    //private FrameLayout lay_main;
    private JSONObject object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);
        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        getProfileCall(edit_img);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        edit_img = findViewById(R.id.edit_img);
        //lay_main = findViewById(R.id.lay_main);
        rl_Loader = findViewById(R.id.rl_Loader);

        email_img = findViewById(R.id.email_edittext);
        facebook_img = findViewById(R.id.facebook_edittext);
        twitter_img = findViewById(R.id.twitter_edittext);
        instagram_img = findViewById(R.id.Instagram_edittext);
        skype_img = findViewById(R.id.Skype_edittext);
        telegram_img = findViewById(R.id.Telegram_edittext);

        user_image = findViewById(R.id.user_image);
        txt_username = findViewById(R.id.txt_username);
        txt_mobile = findViewById(R.id.txt_mobile);

        //TextView txtCity = findViewById(R.id.city);

        //txtCity.setText(object.optString("city", "No City"));

        txt_city = findViewById(R.id.city); // Už žiadne .setText(object...) tu v onCreate!


        txt_gender = findViewById(R.id.txt_gender);
        txt_to_gender = findViewById(R.id.txt_to_gender);
        txt_age = findViewById(R.id.txt_age);
        txt_about = findViewById(R.id.txt_about);

        // BEZPEČNÉ PRIRADENIE LISTENEROV (Len ak prvky v XML existujú!)
        if (back_btn != null) back_btn.setOnClickListener(this);
        if (edit_img != null) edit_img.setOnClickListener(this);
        if (user_image != null) user_image.setOnClickListener(this);
    }


    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == edit_img) {
            startActivity(new Intent(getApplicationContext(), PersonalInformationActivity.class).putExtra("type", "edit"));
        } else if (view == user_image) {
            showImageSelectionDialog(); // PRIDANÉ: Otvorenie výberu po kliknutí na fotku
        }
    }

    private void getProfileCall(final View v) {
        if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);

        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject resObj) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                try {
                    object = resObj;
                    //if (lay_main != null) lay_main.setVisibility(View.VISIBLE);

                    if (user_image != null) {
                        Glide.with(MyProfileActivity.this)
                                .load(object.optString("user_image", ""))
                                .placeholder(R.drawable.ic_camera_3)
                                .into(user_image);
                    }

                    // --- BEZPEČNÝ VÝPOČET VEKU S NULL POISTKAMI ---
                    String dobStr = object.optString("dob", "");
                    if (dobStr.contains("-")) {
                        try {
                            String dobArray[] = dobStr.split("-");
                            if (dobArray.length == 3 && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                int age = getAge(Integer.parseInt(dobArray[0]), Integer.parseInt(dobArray[1]), Integer.parseInt(dobArray[2]));
                                if (txt_age != null) txt_age.setText("" + age); // Poistka
                            } else {
                                if (txt_age != null) txt_age.setText("-"); // Poistka
                            }
                        } catch (Exception e) {
                            if (txt_age != null) txt_age.setText("-"); // Poistka
                        }
                    } else {
                        if (txt_age != null) txt_age.setText("-"); // Poistka
                    }

                    // --- BEZPEČNÉ NASTAVENIE OSTATNÝCH TEXTOV ---
                    if (txt_username != null) txt_username.setText(object.optString("name", "") + " (" + object.optString("username", "") + ")");
                    if (txt_mobile != null) txt_mobile.setText(object.optString("mobile", ""));
                    // Vlož pod "txt_mobile.setText..." v onSuccess:
                    if (txt_city != null) {
                        txt_city.setText(object.optString("city", "No City"));
                    }

                    if (txt_gender != null) txt_gender.setText(object.optString("gender", ""));
                    if (txt_to_gender != null) txt_to_gender.setText(object.optString("looking_gender", ""));
                    if (txt_about != null) txt_about.setText(object.optString("bio", ""));

                    // --- BEZPEČNÉ NASTAVENIE SOCIÁLNYCH IKON ---
                    if (email_img != null && !object.optString("email", "").isEmpty()) email_img.setVisibility(View.VISIBLE);
                    if (facebook_img != null && !object.optString("facebook_link", "").isEmpty()) facebook_img.setVisibility(View.VISIBLE);
                    if (twitter_img != null && !object.optString("twitter_link", "").isEmpty()) twitter_img.setVisibility(View.VISIBLE);
                    if (instagram_img != null && !object.optString("insta_link", "").isEmpty()) instagram_img.setVisibility(View.VISIBLE);
                    if (skype_img != null && !object.optString("skype_link", "").isEmpty()) skype_img.setVisibility(View.VISIBLE);
                    if (telegram_img != null && !object.optString("telegram_link", "").isEmpty()) telegram_img.setVisibility(View.VISIBLE);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(MyProfileActivity.this, v, errorMessage);
            }
        });
    }


    @RequiresApi(api = Build.VERSION_CODES.O)
    public int getAge(int year, int month, int dayOfMonth) {
        return Period.between(
                LocalDate.of(year, month, dayOfMonth),
                LocalDate.now()
        ).getYears();
    }

    // PRIDANÉ: Spracovanie výsledku po odfotení/výbere z galérie
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            Bitmap bitmap = null;

            if (requestCode == 101 && data != null) { // Galéria
                try {
                    android.net.Uri imageUri = data.getData();
                    bitmap = android.provider.MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (requestCode == 102 && data != null) { // Fotoaparát
                Bundle extras = data.getExtras();
                if (extras != null) {
                    bitmap = (Bitmap) extras.get("data");
                }
            }

            if (bitmap != null) {
                // Zobrazenie loaderu presunieme bezpečne na UI Vlákno
                if (rl_Loader != null) {
                    runOnUiThread(() -> rl_Loader.setVisibility(View.VISIBLE)); // ⬅️ Opravené na VISIBLE pri štarte nahrávania!
                }

                // 1. Kompresia bitmapy do byte poľa (JPEG, 90% kvalita)
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
                byte[] byteData = baos.toByteArray();

                // 2. Referencia na Firebase Storage (nahrá a prepíše starú profilovku)
                com.google.firebase.storage.StorageReference storageRef =
                        com.google.firebase.storage.FirebaseStorage.getInstance().getReference()
                                .child("user_images/" + user_id + ".jpg");

                // 3. Spustenie nahrávania byte poľa
                storageRef.putBytes(byteData)
                        .addOnSuccessListener(taskSnapshot -> {
                            // 4. Po úspešnom nahratí získame verejný odkaz (URL)
                            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                String downloadUrl = uri.toString();

                                Map<String, Object> updates = new HashMap<>();
                                updates.put("user_image", downloadUrl);

                                // 5. Aktualizácia odkazu vo Firestore
                                FirestoreHelper.updateProfile(user_id, updates, new FirestoreHelper.FirestoreCallback<Void>() {
                                    @Override
                                    public void onSuccess(Void result) {
                                        if (rl_Loader != null) {
                                            runOnUiThread(() -> rl_Loader.setVisibility(View.GONE));
                                        }
                                        Toast.makeText(MyProfileActivity.this, "Fotka úspešne zmenená!", Toast.LENGTH_SHORT).show();
                                        Glide.with(MyProfileActivity.this)
                                                .load(downloadUrl)
                                                .placeholder(R.drawable.ic_camera_3)
                                                .into(user_image);
                                    }

                                    @Override
                                    public void onFailure(String errorMessage) {
                                        if (rl_Loader != null) {
                                            runOnUiThread(() -> rl_Loader.setVisibility(View.GONE));
                                        }
                                        Toast.makeText(MyProfileActivity.this, "Chyba uloženia URL vo Firestore: " + errorMessage, Toast.LENGTH_LONG).show();
                                    }
                                });
                            });
                        })
                        .addOnFailureListener(e -> {
                            if (rl_Loader != null) {
                                runOnUiThread(() -> rl_Loader.setVisibility(View.GONE));
                            }
                            Toast.makeText(MyProfileActivity.this, "Chyba nahrávania do Storage: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            }
        }
    }


    private void showImageSelectionDialog() {
        String[] options = {"Vybrať z galérie", "Odfotiť telefónom"};
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Zmeniť profilovú fotku");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openGallery();
            } else if (which == 1) {
                openCamera();
            }
        });
        builder.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 101);
    }

    private void openCamera() {
        Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 102);
    }

    /*
    private String convertBitmapToBase64(Bitmap bitmap) {
        int maxDimension = 300;
        int originalWidth = bitmap.getWidth();
        int originalHeight = bitmap.getHeight();
        int newWidth = maxDimension;
        int newHeight = maxDimension;

        if (originalWidth > originalHeight) {
            newHeight = (int) (maxDimension * ((float) originalHeight / originalWidth));
        } else if (originalHeight > originalWidth) {
            newWidth = (int) (maxDimension * ((float) originalWidth / originalHeight));
        }
        Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos);
        byte[] imageBytes = baos.toByteArray();
        return android.util.Base64.encodeToString(imageBytes, android.util.Base64.DEFAULT);
    }*/
}
