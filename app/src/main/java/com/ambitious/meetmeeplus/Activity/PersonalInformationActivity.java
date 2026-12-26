package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.graphics.Bitmap;
import android.net.Uri;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.annotations.Nullable;
import com.rilixtech.widget.countrycodepicker.Country;
import com.rilixtech.widget.countrycodepicker.CountryCodePicker;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import in.mayanknagwanshi.imagepicker.ImageSelectActivity;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonalInformationActivity extends AppCompatActivity implements View.OnClickListener {
    private AppCompatButton next_btn;
    private ImageButton back_btn;
    private LinearLayout male_lyt, female_lyt, trans_lyt;
    private AppCompatImageView trans_img, female_img, male_img;
    private AppCompatTextView trans_tv, female_tv, male_tv, txt_dob;
    private String user_id, type, lng, phone_code, mobile, user_image, gender = "", username = "", name = "", password = "", cpassword = "", dob = "", city = "", state = "", about = "";
    private ImageView profile_image;
    private ImageView date_img;
    private AppCompatEditText edt_username, edt_name, edt_mobile, edt_city, edt_state, edt_password, edt_cpassword, edt_about;
    private Double latitude, longitude;
    private TextView txt_error;
    private Boolean isNameCorrect, isEdit = false;
    private CountryCodePicker ccp;
    private RelativeLayout rl_Loader;
    private JSONObject object;

    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),

            uri -> {
                if (uri != null) {
                    File copiedFile = copyUriToCache(uri);
                    if (copiedFile != null && copiedFile.exists()) {
                        user_image = copiedFile.getAbsolutePath();
                        Glide.with(PersonalInformationActivity.this)
                                .load(copiedFile)
                                .placeholder(R.drawable.ic_camera_3)
                                .into(profile_image);
                    } else {
                        Toast.makeText(PersonalInformationActivity.this, R.string.file_not_found, Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_information);
        lng = "en";
        type = getIntent().getExtras().getString("type");
        findId();
        //initMethod();  // get Address  GeoLocator ?
        if (type.equalsIgnoreCase("edit")) {

            View lytPasswords = findViewById(R.id.lyt_passwords);

            if (lytPasswords != null) {

                lytPasswords.setVisibility(View.GONE);

            } else {

                // Ak kontajner v XML ešte nemáš, skry aspoň samotné polia

                edt_password.setVisibility(View.GONE);

                edt_cpassword.setVisibility(View.GONE);

            }

            isEdit = true;

            user_id = getData(this, "user_id", "");

            getUserProfileCall(txt_error);

        }
        edt_username.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = edt_username.getText().toString();
                int textLength = text.length();
                if (!isEdit) {
                    if (textLength > 3) {
                        txt_error.setVisibility(View.GONE);
                        getProfileCall(txt_error, text);
                    } else {
                        txt_error.setVisibility(View.VISIBLE);
                        txt_error.setTextColor(getResources().getColor(R.color.colorRed));
                        txt_error.setText(getResources().getString(R.string.minimum_length_must_be_4_characters));
                        isNameCorrect = false;
                    }
                } else {
                    isEdit = false;
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        phone_code = ccp.getSelectedCountryCode();
        ccp.registerPhoneNumberTextView(edt_mobile);
        ccp.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected(Country selectedCountry) {
                phone_code = selectedCountry.getPhoneCode();
            }
        });

        if (type.equalsIgnoreCase("edit")) {

            edt_password.setVisibility(View.GONE);

            edt_cpassword.setVisibility(View.GONE);

        }

    }

    private void findId() {
        next_btn = findViewById(R.id.next_btn);
        back_btn = findViewById(R.id.back_btn);

        profile_image = findViewById(R.id.profile_image);
        edt_username = findViewById(R.id.edt_username);
        edt_name = findViewById(R.id.edt_name);
        ccp = (CountryCodePicker) findViewById(R.id.ccp);
        edt_mobile = findViewById(R.id.edt_mobile);
        txt_dob = findViewById(R.id.txt_dob);
        edt_city = findViewById(R.id.city);
        edt_state = findViewById(R.id.edt_state);
        edt_about = findViewById(R.id.edt_about);
        date_img = findViewById(R.id.date_img);
        edt_password = findViewById(R.id.edt_password);
        edt_cpassword = findViewById(R.id.edt_cpassword);
        txt_error = findViewById(R.id.txt_error);
        rl_Loader = findViewById(R.id.rl_Loader);

        male_lyt = findViewById(R.id.male_lyt);
        female_lyt = findViewById(R.id.female_lyt);
        trans_lyt = findViewById(R.id.trans_lyt);

        trans_img = findViewById(R.id.trans_img);
        female_img = findViewById(R.id.female_img);
        male_img = findViewById(R.id.male_img);

        trans_tv = findViewById(R.id.trans_tv);
        female_tv = findViewById(R.id.female_tv);
        male_tv = findViewById(R.id.male_tv);

        next_btn.setOnClickListener(this);
        back_btn.setOnClickListener(this);
        date_img.setOnClickListener(this);
        profile_image.setOnClickListener(this);

        male_lyt.setOnClickListener(this);
        female_lyt.setOnClickListener(this);
        trans_lyt.setOnClickListener(this);
        txt_dob.setOnClickListener(this);
    }

    private void showImageSelectionDialog() {

        String[] options = {"Vybrať z galérie", "Odfotiť telefónom"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);

        builder.setTitle("Vybrať profilovú fotku");

        builder.setItems(options, new android.content.DialogInterface.OnClickListener() {

            @Override

            public void onClick(android.content.DialogInterface dialog, int which) {

                if (which == 0) {

                    openGallery(); // Otvorí galériu

                } else if (which == 1) {

                    openCamera();  // Otvorí foťák

                }

            }

        });

        builder.show();

    }

    @Override
    public void onClick(View view) {
        if (view == next_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edt_city.getWindowToken(), 0);
            validate();
        } else if (view == back_btn) {
            finish();
        } else if (view == male_lyt) {
            loadGender(1);
        } else if (view == female_lyt) {
            loadGender(2);
        } else if (view == trans_lyt) {
            loadGender(3);
        } else if (view == date_img) {
            datePicker();
        } else if (view == profile_image) {
            //imagePickerLauncher.launch("image/*");
            //intent.putExtra(ImageSelectActivity.FLAG_COMPRESS, true);//default is true
            //intent.putExtra(ImageSelectActivity.FLAG_CAMERA, true);//default is true
            //intent.putExtra(ImageSelectActivity.FLAG_GALLERY, true);//default is true
            //startActivityForResult(intent, 200);
            showImageSelectionDialog(); // <--- TU zavoláme naše vyskakovacie menu!

        } else if (view == txt_dob) {
            datePicker();
        }
    }
/*
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == Activity.RESULT_OK) {
            user_image = data.getStringExtra(ImageSelectActivity.RESULT_FILE_PATH);
            try {
                File imgFile = new File(user_image);
                if (imgFile.exists()) {
                    Glide.with(PersonalInformationActivity.this)
                            .load(user_image)
                            .placeholder(R.drawable.ic_camera_3)
                            .into(profile_image);

                } else {
                    Toast.makeText(PersonalInformationActivity.this, R.string.file_not_found, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
*/


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            Bitmap bitmap = null;

            if (requestCode == 101 && data != null) { // 1. Galéria
                try {
                    android.net.Uri imageUri = data.getData();
                    bitmap = android.provider.MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (requestCode == 102 && data != null) { // 2. Fotoaparát
                Bundle extras = data.getExtras();
                if (extras != null) {
                    bitmap = (Bitmap) extras.get("data");
                }
            }

            if (bitmap != null) {
                if (rl_Loader != null) {
                    runOnUiThread(() -> rl_Loader.setVisibility(View.VISIBLE));
                }

                // 1. Kompresia bitmapy do byte poľa
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
                byte[] byteData = baos.toByteArray();

                // 2. Unikátny názov súboru (použijeme ID, ak existuje, inak vygenerujeme UUID)
                String fileName = (user_id != null && !user_id.isEmpty()) ? user_id : java.util.UUID.randomUUID().toString();

                com.google.firebase.storage.StorageReference storageRef =
                        com.google.firebase.storage.FirebaseStorage.getInstance().getReference()
                                .child("user_images/" + fileName + ".jpg");

                // 3. Nahrávanie byte poľa na Firebase Storage
                storageRef.putBytes(byteData)
                        .addOnSuccessListener(taskSnapshot -> {
                            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                if (rl_Loader != null) {
                                    runOnUiThread(() -> rl_Loader.setVisibility(View.GONE));
                                }

                                // 4. Uložíme verejnú URL adresu (nahradí Base64!)
                                user_image = uri.toString();

                                // 5. Zobrazenie v kruhu cez Glide
                                Glide.with(PersonalInformationActivity.this)
                                        .load(user_image)
                                        .placeholder(R.drawable.ic_camera_3)
                                        .into(profile_image);

                                Toast.makeText(PersonalInformationActivity.this, "Fotka úspešne nahratá!", Toast.LENGTH_SHORT).show();
                            });
                        })
                        .addOnFailureListener(e -> {
                            if (rl_Loader != null) {
                                runOnUiThread(() -> rl_Loader.setVisibility(View.GONE));
                            }
                            Toast.makeText(PersonalInformationActivity.this, "Chyba nahrávania: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            }
        }
    }




    private void validate() {
        username = edt_username.getText().toString();
        name = edt_name.getText().toString();
        mobile = edt_mobile.getText().toString();
        city = edt_city.getText().toString();
        state = edt_state.getText().toString();
        about = edt_about.getText().toString();
        password = edt_password.getText().toString();
        cpassword = edt_cpassword.getText().toString();

        if (user_image == null) {
            user_image = "";
        }

        if (gender.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.select_gender));
        } else if (username.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_username));
        } else if (name.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_full_name));
        } else if (mobile.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_mobile_number));

            // Tieto tri podmienky overujeme IBA pri registrácii (keď type nie je "edit") [1]
        } else if (!type.equalsIgnoreCase("edit") && password.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_password));
        } else if (!type.equalsIgnoreCase("edit") && cpassword.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_password));
        } else if (!type.equalsIgnoreCase("edit") && !password.equals(cpassword)) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.password_not_match));

        } else {
            mobile = phone_code + "-" + mobile;
            if (type.equalsIgnoreCase("edit")) {
                Intent i = new Intent(getApplicationContext(), ImlookingActivity.class);
                i.putExtra("mobile", mobile);
                i.putExtra("user_image", user_image);
                i.putExtra("gender", gender);
                i.putExtra("username", username);
                i.putExtra("name", name);
                i.putExtra("dob", dob != null ? dob : "");
                i.putExtra("city", city);
                i.putExtra("latitude", latitude != null ? "" + String.format("%.5f", latitude) : "");
                i.putExtra("longitude", longitude != null ? "" + String.format("%.5f", longitude) : "");
                i.putExtra("state", state);
                i.putExtra("password", password);
                i.putExtra("about", about);
                i.putExtra("type", type);
                i.putExtra("object", "" + object);
                startActivity(i);
            } else {
                getUsersCall(edt_about);
            }
        }
    } // <--- Správne uzatvára celú metódu validate()!




    /*private void initMethod() {
        GPSTracker track = new GPSTracker(PersonalInformationActivity.this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            Log.e("latitude", "---->" + latitude);
            Log.e("longitude", "---->" + longitude);
            getAddress();
        } else {
            track.showSettingsAlert();
        }
    }*/

    /*private void getAddress() {
        try {
            Geocoder geocoder;
            List<Address> addresses = null;
            geocoder = new Geocoder(PersonalInformationActivity.this, Locale.getDefault());

            try {
                addresses = geocoder.getFromLocation(latitude, longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
            } catch (IOException e) {
                e.printStackTrace();
            }

            address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
//            String addresss = addresses.get(0).getLocality();
//            String state = addresses.get(0).getAdminArea();
//            String country = addresses.get(0).getCountryName();
//            String postalCode = addresses.get(0).getPostalCode();
//            String knownName = addresses.get(0).getFeatureName();

            edt_address.setText(address);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    private void datePicker() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.date_picker_dialog, null);

        final android.widget.NumberPicker dayPicker = dialogView.findViewById(R.id.picker_day);
        final android.widget.NumberPicker monthPicker = dialogView.findViewById(R.id.picker_month);
        final android.widget.NumberPicker yearPicker = dialogView.findViewById(R.id.picker_year);

        final Calendar c = Calendar.getInstance();
        int currentYear = c.get(Calendar.YEAR);

        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(31);
        dayPicker.setValue(15);

        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(6);

        yearPicker.setMinValue(1940);
        yearPicker.setMaxValue(currentYear);
        yearPicker.setValue(1995);

        if (dob != null && dob.contains("-")) {
            try {
                String[] parts = dob.split("-");
                if (parts.length == 3) {
                    yearPicker.setValue(Integer.parseInt(parts[0]));
                    monthPicker.setValue(Integer.parseInt(parts[1]));
                    dayPicker.setValue(Integer.parseInt(parts[2]));
                }
            } catch (Exception ignored) {}
        }

        builder.setView(dialogView)
                .setPositiveButton(R.string.ok, new android.content.DialogInterface.OnClickListener() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void onClick(android.content.DialogInterface dialogInterface, int i) {
                        int selectedYear = yearPicker.getValue();
                        int selectedMonth = monthPicker.getValue();
                        int selectedDay = dayPicker.getValue();

                        int age = getAge(selectedYear, selectedMonth, selectedDay);
                        if (age < 18) {
                            CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.age_error));
                        } else {
                            String strMonth = selectedMonth < 10 ? "0" + selectedMonth : "" + selectedMonth;
                            String strDay = selectedDay < 10 ? "0" + selectedDay : "" + selectedDay;

                            dob = selectedYear + "-" + strMonth + "-" + strDay;
                            txt_dob.setText(strDay + "-" + strMonth + "-" + selectedYear);
                        }
                    }
                })
                .setNegativeButton(R.string.cancel, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                });

        androidx.appcompat.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public int getAge(int year, int month, int dayOfMonth) {
        return Period.between(
                LocalDate.of(year, month, dayOfMonth),
                LocalDate.now()
        ).getYears();
    }

    private void loadGender(int gen) {
        if (gen == 1) {

            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));

            male_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            female_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            trans_tv.setTextColor(getResources().getColor(R.color.colorBlack));

            gender = "Male";
        } else if (gen == 2) {
            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));

            male_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            female_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            trans_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            gender = "Female";
        } else if (gen == 3) {
            male_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            female_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg));
            trans_lyt.setBackground(getResources().getDrawable(R.drawable.gender_bkg2));

            male_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            female_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorGray));
            trans_img.setColorFilter(ContextCompat.getColor(getApplicationContext(), R.color.colorWhite));

            male_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            female_tv.setTextColor(getResources().getColor(R.color.colorBlack));
            trans_tv.setTextColor(getResources().getColor(R.color.colorWhite));
            gender = "Trans";
        }
    }

    private void getUsersCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);
        com.ambitious.meetmeeplus.App.FirestoreHelper.checkMobileExists(mobile, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                rl_Loader.setVisibility(View.GONE);
                if (exists) {
                    CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.str_mobile_error));
                } else {
                    Intent i = new Intent(getApplicationContext(), ImlookingActivity.class);
                    i.putExtra("mobile", mobile);
                    i.putExtra("user_image", user_image);
                    i.putExtra("gender", gender);
                    i.putExtra("username", username);
                    i.putExtra("name", name);
                    i.putExtra("dob", dob);
                    i.putExtra("city", city);
                    i.putExtra("latitude", "" + latitude);
                    i.putExtra("longitude", "" + longitude);
                    i.putExtra("state", state);
                    i.putExtra("password", password);
                    i.putExtra("about", about);
                    i.putExtra("type", type);
                    startActivity(i);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, errorMessage);
            }
        });
    }

    private void getUserProfileCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);

        com.ambitious.meetmeeplus.App.FirestoreHelper.getUserProfile(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onSuccess(JSONObject resObj) {
                rl_Loader.setVisibility(View.GONE);
                Log.d("MEETMEE_DEBUG", "Firestore dáta: " + resObj.toString());
                try {
                    object = resObj; // Uložíme do globálnej premennej pre registráciu

                    user_image = object.optString("user_image", "");
                    Glide.with(PersonalInformationActivity.this)
                            .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.ic_camera_3)
                            .placeholder(R.drawable.ic_camera_3)
                            .into(profile_image);

                    gender = object.optString("gender", "");
                    if (gender.equalsIgnoreCase("Male")) {
                        loadGender(1);
                    } else if (gender.equalsIgnoreCase("Female")) {
                        loadGender(2);
                    } else if (gender.equalsIgnoreCase("Trans")) {
                        loadGender(3);
                    }

                    isNameCorrect = true;
                    txt_error.setVisibility(View.GONE);

                    dob = object.optString("dob", "");

                    // 1. PREDVYPLNENIE TEXTOVÝCH POLÍ (Presunuté hore, aby prebehlo bezpečne) [1]
                    edt_username.setText(object.optString("username", ""));
                    edt_name.setText(object.optString("name", ""));

                    String fullMobile = object.optString("mobile", "");
                    if (fullMobile.contains("-")) {
                        edt_mobile.setText(fullMobile.split("-")[1]);
                    } else {
                        edt_mobile.setText(fullMobile);
                    }

                    txt_dob.setText(dob);
                    edt_city.setText(object.optString("city", ""));
                    edt_state.setText(object.optString("state", ""));
                    edt_about.setText(object.optString("bio", "")); // Firestore používa "bio"

                    edt_username.setFocusable(false);

                    // 2. BEZPEČNÉ PARSOVANIE SÚRADNÍC NA KONCI (Chyba neovplyvní predvyplnenie textov!) [1]
                    try {
                        String latStr = object.optString("lat", "");
                        String lngStr = object.optString("lng", "");
                        if (!latStr.isEmpty() && !latStr.equalsIgnoreCase("null")) {
                            latitude = Double.valueOf(latStr);
                        }
                        if (!lngStr.isEmpty() && !lngStr.equalsIgnoreCase("null")) {
                            longitude = Double.valueOf(lngStr);
                        }
                    } catch (Exception e) {
                        Log.e("PersonalInformation", "Chyba pri parsovaní GPS súradníc", e);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, v, errorMessage);
            }
        });
    }



    private void getProfileCall(final View v, String username) {
        String text = edt_username.getText().toString();
        int textLength = text.length();
        if (textLength > 3) {
            com.ambitious.meetmeeplus.App.FirestoreHelper.checkUsernameExists(username, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean exists) {
                    if (exists) {
                        txt_error.setVisibility(View.VISIBLE);
                        txt_error.setTextColor(getResources().getColor(R.color.colorRed));
                        txt_error.setText(getResources().getString(R.string.username_error));
                        isNameCorrect = false;
                    } else {
                        txt_error.setVisibility(View.VISIBLE);
                        txt_error.setTextColor(getResources().getColor(R.color.colorGreen));
                        txt_error.setText(getResources().getString(R.string.username_success));
                        isNameCorrect = true;
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e("PersonalInformation", "Username check failed: " + errorMessage);
                }
            });
        } else {
            txt_error.setVisibility(View.VISIBLE);
            txt_error.setTextColor(getResources().getColor(R.color.colorRed));
            txt_error.setText(getResources().getString(R.string.minimum_length_must_be_4_characters));
            isNameCorrect = false;
        }
    }

    private File copyUriToCache(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            File tempFile = new File(getCacheDir(), "profile_" + System.currentTimeMillis() + ".jpg");
            OutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Otvorenie galérie mobilu
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 101);
    }

    // Spustenie fotoaparátu
    private void openCamera() {
        Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 102);
    }


}