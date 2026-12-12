package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
    private String user_id, type, lng, phone_code, mobile, user_image, gender = "", username = "", name = "", password = "", cpassword = "", dob = "", address = "", state = "", about = "";
    private CircleImageView profile_image;
    private ImageView date_img;
    private AppCompatEditText edt_username, edt_name, edt_mobile, edt_address, edt_state, edt_password, edt_cpassword, edt_about;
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
        initMethod();
        if (type.equalsIgnoreCase("edit")) {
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
        edt_address = findViewById(R.id.edt_address);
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

    @Override
    public void onClick(View view) {
        if (view == next_btn) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(edt_address.getWindowToken(), 0);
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
            imagePickerLauncher.launch("image/*");
            //intent.putExtra(ImageSelectActivity.FLAG_COMPRESS, true);//default is true
            //intent.putExtra(ImageSelectActivity.FLAG_CAMERA, true);//default is true
            //intent.putExtra(ImageSelectActivity.FLAG_GALLERY, true);//default is true
            //startActivityForResult(intent, 200);
        } else if (view == txt_dob) {
            datePicker();
        }
    }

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

    private void validate() {
        username = edt_username.getText().toString();
        name = edt_name.getText().toString();
        mobile = edt_mobile.getText().toString();
        address = edt_address.getText().toString();
        state = edt_state.getText().toString();
        about = edt_about.getText().toString();
        password = edt_password.getText().toString();
        cpassword = edt_cpassword.getText().toString();
        if (user_image == null) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.setect_image));
        } else if (gender.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.select_gender));
        } else if (username.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_username));
        } else if (name.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_full_name));
        } else if (mobile.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_mobile_number));
        } else if (dob.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_dob));
        } else if (address.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_address));
        } else if (state.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_state));
        } else if (password.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_password));
        } else if (cpassword.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_password));
        } else if (!password.equals(cpassword)) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.password_not_match));
        } else if (about.equalsIgnoreCase("")) {
            CustomSnakbar.showErrorSnakabar(this, edt_about, getString(R.string.enter_about));
        } else {
            mobile = phone_code + "-" + mobile;
            if (type.equalsIgnoreCase("edit")) {
                Intent i = new Intent(getApplicationContext(), ImlookingActivity.class);
                i.putExtra("mobile", mobile);
                i.putExtra("user_image", user_image);
                i.putExtra("gender", gender);
                i.putExtra("username", username);
                i.putExtra("name", name);
                i.putExtra("dob", dob);
                i.putExtra("address", address);
                i.putExtra("latitude", "" + String.format("%.5f", latitude));
                i.putExtra("longitude", "" + String.format("%.5f", longitude));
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
    }

    private void initMethod() {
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
    }

    private void getAddress() {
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
    }

    private void datePicker() {
        final Calendar c = Calendar.getInstance();
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        monthOfYear = monthOfYear + 1;

                        int age = getAge(year, monthOfYear, dayOfMonth);
                        if (age < 18) {
                            CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.age_error));
                        } else {
                            String str_monthOfYear = "" + monthOfYear;
                            if (monthOfYear < 10) {
                                str_monthOfYear = "0" + monthOfYear;
                            }
                            if (dayOfMonth < 10) {
                                dob = year + "-" + str_monthOfYear + "-0" + dayOfMonth;
                                txt_dob.setText("0" + dayOfMonth + "-" + str_monthOfYear + "-" + year);
                            } else {
                                dob = year + "-" + str_monthOfYear + "-" + dayOfMonth;
                                txt_dob.setText(dayOfMonth + "-" + str_monthOfYear + "-" + year);
                            }
                        }
                    }
                }, mYear, mMonth, mDay);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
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
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_users(mobile, "");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    rl_Loader.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Login" + object);
                        if (object.getString("status").equalsIgnoreCase("1")) {
                            CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.str_mobile_erorr));
                        } else {
                            Intent i = new Intent(getApplicationContext(), ImlookingActivity.class);
                            i.putExtra("mobile", mobile);
                            i.putExtra("user_image", user_image);
                            i.putExtra("gender", gender);
                            i.putExtra("username", username);
                            i.putExtra("name", name);
                            i.putExtra("dob", dob);
                            i.putExtra("address", address);
                            i.putExtra("latitude", "" + latitude);
                            i.putExtra("longitude", "" + longitude);
                            i.putExtra("state", state);
                            i.putExtra("password", password);
                            i.putExtra("about", about);
                            i.putExtra("type", type);
                            startActivity(i);
                        }
                    } else {
                        CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.connection_error));
            }
        });
    }

    private void getUserProfileCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_profile(user_id);
        call.enqueue(new Callback<ResponseBody>() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");

                            user_image = object.getString("user_image");

                            Glide.with(PersonalInformationActivity.this)
                                    .load(user_image)
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(profile_image);

                            gender = object.getString("gender");

                            latitude = Double.valueOf(object.getString("lat"));
                            longitude = Double.valueOf(object.getString("lng"));

                            if (gender.equalsIgnoreCase("Male")) {
                                loadGender(1);
                            } else if (gender.equalsIgnoreCase("Female")) {
                                loadGender(2);
                            } else {
                                loadGender(3);
                            }

                            isNameCorrect = true;
                            txt_error.setVisibility(View.GONE);

                            dob = object.getString("dob");

                            edt_username.setText(object.getString("username"));
                            edt_name.setText(object.getString("name"));
                            edt_mobile.setText(object.getString("mobile").split("-")[1]);
                            txt_dob.setText(dob);
                            edt_address.setText(object.getString("address"));
                            edt_state.setText(object.getString("state"));
                            edt_password.setText(object.getString("password"));
                            edt_cpassword.setText(object.getString("password"));
                            edt_about.setText(object.getString("bio"));

                            edt_username.setFocusable(false);

                        } else {
                            CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(PersonalInformationActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(PersonalInformationActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void getProfileCall(final View v, String username) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_check(username);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        String text = edt_username.getText().toString();
                        int textLength = text.length();
                        if (textLength > 3) {
                            if (object.getString("status").equals("1")) {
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
                        } else {
                            txt_error.setVisibility(View.VISIBLE);
                            txt_error.setTextColor(getResources().getColor(R.color.colorRed));
                            txt_error.setText(getResources().getString(R.string.minimum_length_must_be_4_characters));
                            isNameCorrect = false;
                        }
                    } else {
                        CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                CustomSnakbar.showErrorSnakabar(PersonalInformationActivity.this, edt_about, getString(R.string.connection_error));
            }
        });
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

}