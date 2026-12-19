package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.App.MyBounceInterpolator;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity implements View.OnClickListener, OnMapReadyCallback {

    private GoogleMap mMap;
    private AppCompatImageView img_show, img_hide;
    private LinearLayout status_lyt, setting_lyt, chat_lyt, profile_lyt, paln_lyt;
    private RelativeLayout r_lyt1, r_lyt2;
    private FrameLayout f_lyt;
    private Double latitude, longitude, new_latitude, new_longitude;
    private ImageView img_list;
    private CircleImageView profile_image;
    private TextView txt_pluse, txt_km, txt_minus, txt_zoomIn, txt_zCount, txt_zoomOut;
    private int distance = 200, zoomCount;
    private RelativeLayout rl_Loader;
    private float zoomSize = 16.75f;
    private String user_id, user_image, firebaseToken;

    private String user_name = "Ja";
    private String user_age = "";

    private List<UsersResult> list;
    private Marker myMarker;

    private CheckBox chk_info;
    private ImageView img_gps;
    private String old_img = "";
    private boolean isFirst = true;
    private boolean isMarkerRotating = false;

    private List<String> myInterests = new ArrayList<>();
    private java.util.Set<String> shownMatchPopups = new java.util.HashSet<>();

    private android.location.LocationManager locationManager;
    private android.location.LocationListener locationListener;

    private String user_username = "Ja";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (!getData(this, "distance", "").equalsIgnoreCase("")) {
            distance = Integer.parseInt(getData(this, "distance", ""));
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        findId();
        txt_km.setText(distance + " km");

        getFirebaseToken();
        user_id = getData(this, "user_id", "");

        chk_info.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                isFirst = true;
                loadMap();
            }
        });
    }

    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w("Error", "Fetching FCM token failed", task.getException());
                            return;
                        }
                        firebaseToken = task.getResult();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            getProfileCall(txt_km);
            updateProfileInFirestore();
        } else {
            track.showSettingsAlert();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    private void locationUpdate() {
        try {
            locationManager = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);

            locationListener = new android.location.LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    new_latitude = location.getLatitude();
                    new_longitude = location.getLongitude();

                    latitude = new_latitude;
                    longitude = new_longitude;

                    if (myMarker != null) {
                        myMarker.setPosition(new LatLng(latitude, longitude));
                    }

                    updateProfileInFirestore();
                }

                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {}
                @Override
                public void onProviderEnabled(@NonNull String provider) {}
                @Override
                public void onProviderDisabled(@NonNull String provider) {}
            };

            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                locationManager.requestLocationUpdates(android.location.LocationManager.GPS_PROVIDER, 10000, 3, locationListener);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void findId() {
        img_show = findViewById(R.id.img_show);
        img_hide = findViewById(R.id.img_hide);
        r_lyt1 = findViewById(R.id.r_lyt1);
        r_lyt2 = findViewById(R.id.r_lyt2);
        f_lyt = findViewById(R.id.f_lyt);
        rl_Loader = findViewById(R.id.rl_Loader);
        chk_info = findViewById(R.id.chk_info);
        img_gps = findViewById(R.id.img_gps);

        txt_pluse = findViewById(R.id.txt_pluse);
        txt_km = findViewById(R.id.txt_km);
        txt_minus = findViewById(R.id.txt_minus);

        txt_zoomIn = findViewById(R.id.txt_zoomIn);
        txt_zCount = findViewById(R.id.txt_zCount);
        txt_zoomOut = findViewById(R.id.txt_zoomOut);

        profile_image = findViewById(R.id.profile_image);
        img_list = findViewById(R.id.img_list);

        status_lyt = findViewById(R.id.status_lyt);
        setting_lyt = findViewById(R.id.setting_lyt);
        chat_lyt = findViewById(R.id.chat_lyt);
        profile_lyt = findViewById(R.id.profile_lyt);
        paln_lyt = findViewById(R.id.paln_lyt);

        profile_image.setOnClickListener(this);
        img_list.setOnClickListener(this);

        profile_lyt.setOnClickListener(this);
        paln_lyt.setOnClickListener(this);

        img_show.setOnClickListener(this);
        img_hide.setOnClickListener(this);

        status_lyt.setOnClickListener(this);
        setting_lyt.setOnClickListener(this);
        chat_lyt.setOnClickListener(this);
        profile_lyt.setOnClickListener(this);
        paln_lyt.setOnClickListener(this);

        txt_pluse.setOnClickListener(this);
        txt_minus.setOnClickListener(this);
        txt_zoomIn.setOnClickListener(this);
        txt_zoomOut.setOnClickListener(this);
        txt_km.setOnClickListener(this);
        img_gps.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == img_show) {
            r_lyt2.setVisibility(View.GONE);
            r_lyt1.setVisibility(View.VISIBLE);
            final Animation myAnim = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.bounce1);
            MyBounceInterpolator interpolator = new MyBounceInterpolator(0.1, 20);
            myAnim.setInterpolator(interpolator);
            f_lyt.startAnimation(myAnim);
        } else if (view == img_hide) {
            r_lyt2.setVisibility(View.VISIBLE);
            r_lyt1.setVisibility(View.GONE);
        } else if (view == setting_lyt) {
            startActivity(new Intent(getApplicationContext(), SettingActivity.class));
        } else if (view == chat_lyt) {
            startActivity(new Intent(getApplicationContext(), HistoryActivity.class));
        } else if (view == paln_lyt) {
            startActivity(new Intent(getApplicationContext(), SubscriptionActivity.class));
        } else if (view == status_lyt) {
            startActivity(new Intent(getApplicationContext(), ShowStatusActivity.class));
        } else if (view == profile_lyt) {
            startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
        } else if (view == img_list) {
            startActivity(new Intent(getApplicationContext(), UserListActivity.class).putExtra("distance", "" + distance));
        } else if (view == profile_image) {
            startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
        } else if (view == txt_pluse) {
            loadKm(1);
        } else if (view == txt_minus) {
            loadKm(-1);
        } else if (view == txt_zoomIn) {
            mapZoom(true);
        } else if (view == txt_zoomOut) {
            mapZoom(false);
        } else if (view == txt_km) {
            showEditDialog();
        } else if (view == img_gps) {
            zoomSize = 16.75f;
            txt_zCount.setText("75");
            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);
        }
    }

    private void showEditDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(HomeActivity.this);
        View parentView = getLayoutInflater().inflate(R.layout.add_dis_dialog, null);
        if (dialog.getWindow() != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            dialog.getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        dialog.setContentView(parentView);

        EditText edt_distance = dialog.findViewById(R.id.edt_distance);
        Button btn_cancel = dialog.findViewById(R.id.btn_cancel);
        Button btn_submit = dialog.findViewById(R.id.btn_submit);

        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData(HomeActivity.this, "user_id", "");
                saveData(HomeActivity.this, "ldata", "");
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);

                finish();

                dialog.dismiss();

            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!edt_distance.getText().toString().equalsIgnoreCase("")) {
                    distance = Integer.parseInt(edt_distance.getText().toString());
                    txt_km.setText(distance + " km");
                    saveData(HomeActivity.this, "distance", "" + distance);
                    isFirst = true;
                    loadMap();
                    dialog.dismiss();
                }
            }
        });

        dialog.show();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setInfoWindowAdapter(new MyInfoWindowAdapter());
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.setPadding(0, 0, 0, 100);

        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                LatLng center = mMap.getCameraPosition().target;
                getUsersCallForLocation(center.latitude, center.longitude);
            }
        });

        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);
            rl_Loader.setVisibility(View.VISIBLE);
            locationUpdate();
        } else {
            track.showSettingsAlert();
        }

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                String title = marker.getTitle() != null ? marker.getTitle() : "Bez mena";
                String snippet = marker.getSnippet();

                if (snippet != null && !snippet.isEmpty()) {
                    otvorMenuPreUzivatela(marker);
                }
                return true;
            }
        });
    }

    private void getUsersCallForLocation(double centerLat, double centerLng) {
        FirestoreHelper.getUsersList(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> resultList) {
                rl_Loader.setVisibility(View.GONE);
                if (mMap == null) return;
                mMap.clear();
                drawMyOwnMarker();

                for (UsersResult user : resultList) {
                    if (user.getUserId().equalsIgnoreCase(user_id)) continue;
                    if (user.getLat() == null || user.getLng() == null) continue;

                    try {
                        double userLat = Double.parseDouble(user.getLat());
                        double userLng = Double.parseDouble(user.getLng());

                        float[] results = new float[1];
                        Location.distanceBetween(centerLat, centerLng, userLat, userLng, results);
                        float distanceInKm = results[0] / 1000;

                        if (distanceInKm <= distance) {
                            List<String> otherInterests = user.getInterests();
                            int matchPercent = calculateMatchPercentage(myInterests, otherInterests);

                            if (matchPercent == 100) {
                                showInterestMatchDialog(user);
                            }

                            String textToShow = matchPercent > 0
                                    ? "Match " + matchPercent + "%"
                                    : String.format("%.0f km", distanceInKm);

                            addCustomMarker(userLat, userLng, user.getUserImage(), user.getName(), textToShow, new Gson().toJson(user));
                        }
                    } catch (NumberFormatException e) {
                        Log.e("HomeActivity", "Chyba pri prevode", e);
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
            }
        });
    }

    private void drawMyOwnMarker() {
        if (latitude != null && longitude != null) {
            try {
                final JSONObject myData = new JSONObject();
                myData.put("name", user_name);
                myData.put("age", user_age);
                myData.put("distance", "Ja");
                myData.put("user_image", user_image != null ? user_image : "");
                myData.put("user_id", user_id);

                Glide.with(HomeActivity.this)
                        .asBitmap()
                        .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                String style = getData(HomeActivity.this, "marker_style", "edge");
                                Bitmap finalMarker;

                                // 1. ZÁLOHA: Načítame naposledy úspešne uložené mesto pre prípad, že sme offline! [1]
                                String myCity = getData(HomeActivity.this, "cached_city", "Locating...");

                                try {
                                    android.location.Geocoder geocoder = new android.location.Geocoder(HomeActivity.this, Locale.getDefault());
                                    List<android.location.Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                                    if (addresses != null && !addresses.isEmpty()) {
                                        myCity = addresses.get(0).getLocality(); // Získa napr. "Bratislava"

                                        // Uložíme úspešný preklad pre offline režim! [1]
                                        saveData(HomeActivity.this, "cached_city", myCity);
                                    }
                                } catch (Exception e) {
                                    // Ak sme offline, Geocoder zlyhá, ale v myCity zostane bezpečne načítané mesto z cache! [1]
                                    Log.e("MEETMEE_DEBUG", "Geocoder offline, používam cache: " + e.getMessage());
                                }

                                // 2. Vykreslíme marker [1]
                                if (style.equalsIgnoreCase("edge")) {
                                    finalMarker = getSquareMarkerBitmap(resource, user_username, user_age, myCity);
                                } else {
                                    finalMarker = getCircularBitmap(resource);
                                }

                                myMarker = mMap.addMarker(new MarkerOptions()
                                        .position(new LatLng(latitude, longitude))
                                        .snippet(myData.toString())
                                        .title("Ja")
                                        .icon(BitmapDescriptorFactory.fromBitmap(finalMarker)));
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {}
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }




    private void otvorMenuPreUzivatela(Marker marker) {
        if (marker.getSnippet() == null) return;
        try {
            JSONObject object = new JSONObject(marker.getSnippet());
            String tempId = object.optString("user_id", "");
            if (tempId.isEmpty()) {
                tempId = object.optString("userId", "");
            }

            final String parentId = tempId;
            final String userName = object.optString("name", "Užívateľ");

            if (parentId.isEmpty()) return;

            String[] options = {"Zobraziť profil", "Spustiť čet"};
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(HomeActivity.this);
            builder.setTitle("Čo chcete urobiť s " + userName + "?");
            builder.setItems(options, new android.content.DialogInterface.OnClickListener() {
                @Override
                public void onClick(android.content.DialogInterface dialog, int which) {
                    if (which == 0) {
                        if (parentId.equals(user_id)) {
                            startActivity(new Intent(HomeActivity.this, MyProfileActivity.class));
                        } else {

                            Intent intent = new Intent(HomeActivity.this, ViewProfileActivity.class);
                            intent.putExtra("user_id", parentId);
                            startActivity(intent);

                        }
                    } else if (which == 1) {
                        Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
                        intent.putExtra("receiver_id", parentId);
                        intent.putExtra("name", userName);
                        startActivity(intent);
                    }
                }
            });
            builder.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void getUsersCall(final View v) {

        rl_Loader.setVisibility(View.VISIBLE);
        FirestoreHelper.getUsersList(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> resultList) {
                rl_Loader.setVisibility(View.GONE);
                list = resultList;

                if (mMap != null) {
                    mMap.clear();

                    if (latitude != null && longitude != null) {
                        try {
                            final JSONObject myData = new JSONObject();
                            myData.put("name", user_name);
                            myData.put("age", user_age);
                            myData.put("distance", String.format("GPS: %.4f, %.4f", latitude, longitude));
                            myData.put("user_image", user_image != null ? user_image : "");
                            myData.put("user_id", user_id);

                            Glide.with(HomeActivity.this)
                                    .asBitmap()
                                    .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)
                                    .into(new CustomTarget<Bitmap>() {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            String style = getData(HomeActivity.this, "marker_style", "edge");
                                            Bitmap finalMarker;
                                            //String shortGps = String.format("GPS: %.3f, %.3f", latitude, longitude);

                                            String myCity = "Locating...";
                                            try {

                                                android.location.Geocoder geocoder = new android.location.Geocoder(HomeActivity.this, java.util.Locale.getDefault());

                                                java.util.List<android.location.Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

                                                if (addresses != null && !addresses.isEmpty()) {

                                                    myCity = addresses.get(0).getLocality(); // Získa napr. "Bratislava"

                                                }

                                            } catch (Exception e) {

                                                android.util.Log.e("MEETMEE_DEBUG", "Chyba zamerania tvojho mesta: " + e.getMessage());

                                            }

                                            if (style.equalsIgnoreCase("edge")) {
                                                finalMarker = getSquareMarkerBitmap(resource, "Ja", user_age, myCity);
                                            } else {
                                                finalMarker = getCircularBitmap(resource);
                                            }

                                            myMarker = mMap.addMarker(new MarkerOptions()
                                                    .position(new LatLng(latitude, longitude))
                                                    .snippet(myData.toString())
                                                    .title("Ja")
                                                    .icon(BitmapDescriptorFactory.fromBitmap(finalMarker)));
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {}
                                    });
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    if (list != null) {
                        for (int i = 0; i < list.size(); i++) {
                            String uLat = list.get(i).getLat();
                            String uLng = list.get(i).getLng();

                            if (uLat != null && uLng != null && !uLat.isEmpty() && !uLng.isEmpty()) {
                                try {
                                    double lat = Double.parseDouble(uLat);
                                    double lng = Double.parseDouble(uLng);

                                    List<String> otherInterests = list.get(i).getInterests();
                                    int matchPercent = calculateMatchPercentage(myInterests, otherInterests);

                                    if (matchPercent == 100) {
                                        showInterestMatchDialog(list.get(i));
                                    }

                                    String textToShow = matchPercent > 0
                                            ? "Match " + matchPercent + "%"
                                            : list.get(i).getDistance() + " km";

                                    addCustomMarker(lat, lng, list.get(i).getUserImage(), list.get(i).getName(), textToShow, new Gson().toJson(list.get(i)));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                }

                if (isFirst) {
                    isFirst = false;
                    loadMap();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
            }
        });
    }

    private Marker addCustomMarker(double latitude, double longitude, String image, String name, String distance, String data) {
        LatLng latLng = new LatLng(latitude, longitude);
        String style = getData(HomeActivity.this, "marker_style", "edge");

        // Vytiahneme Username a Vek z JSON dát oponenta [2]
        String usernameVal = "";
        String ageVal = "";
        String stateVal = ""; // OPRAVENÉ: Odstránený preklep "a" na konci riadku!

        try {
            if (data != null && !data.isEmpty()) {
                JSONObject obj = new JSONObject(data);
                usernameVal = obj.optString("username", name); // Použijeme username [2]
                ageVal = obj.optString("age", "");
                stateVal = obj.optString("state", "Locating...");
            }
        } catch (Exception ignored) {}

        Bitmap placeholderBitmap;
        if (style.equalsIgnoreCase("edge")) {
            placeholderBitmap = getSquareMarkerBitmap(android.graphics.BitmapFactory.decodeResource(getResources(), R.drawable.logo_1), usernameVal, ageVal, stateVal);
        } else {
            placeholderBitmap = createStoreMarkerWithBitmap(null, name, distance);
        }

        final Marker marker = mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .snippet(data)
                .title(name)
                .icon(BitmapDescriptorFactory.fromBitmap(placeholderBitmap)));

        if (image != null && !image.isEmpty()) {
            final String finalUsername = usernameVal;
            final String finalAge = ageVal;
            final String finalState = stateVal; // OPRAVENÉ: Pridaná final premenná pre Glide! [2]

            Glide.with(HomeActivity.this)
                    .asBitmap()
                    .load(image)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            if (marker != null) {
                                Bitmap finalBitmap;
                                if (style.equalsIgnoreCase("edge")) {
                                    finalBitmap = getSquareMarkerBitmap(resource, finalUsername, finalAge, finalState); // OPRAVENÉ: Použijeme finalState! [2]
                                } else {
                                    finalBitmap = createStoreMarkerWithBitmap(resource, name, distance);
                                }
                                marker.setIcon(BitmapDescriptorFactory.fromBitmap(finalBitmap));
                            }
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {}
                    });
        }
        return marker;
    }





    private Bitmap createStoreMarkerWithBitmap(Bitmap loadedBitmap, String name, String distance) {
        Bitmap bitmap = null;
        try {
            View markerLayout = getLayoutInflater().inflate(R.layout.view_custom_marker, null);
            ImageView markimage = markerLayout.findViewById(R.id.markimage);
            TextView txt_name = markerLayout.findViewById(R.id.txt_name);
            TextView txt_distance = markerLayout.findViewById(R.id.txt_distance);

            txt_name.setText(name);
            txt_distance.setText(distance);

            if (loadedBitmap != null) {
                markimage.setImageBitmap(loadedBitmap);
            } else {
                markimage.setImageResource(R.drawable.logo_1);
            }

            markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());

            bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            markerLayout.draw(canvas);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    private Bitmap getCircularBitmap(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int size = Math.min(width, height);
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        Bitmap squareBitmap = Bitmap.createBitmap(bitmap, x, y, size, size);
        int targetSize = 90;
        Bitmap output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final android.graphics.Paint paint = new android.graphics.Paint();
        final android.graphics.Rect rect = new android.graphics.Rect(0, 0, targetSize, targetSize);

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(0xff424242);

        float r = targetSize / 2f;
        canvas.drawCircle(r, r, r, paint);
        paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));

        Bitmap scaledSquare = Bitmap.createScaledBitmap(squareBitmap, targetSize, targetSize, true);
        canvas.drawBitmap(scaledSquare, rect, rect, paint);
        return output;
    }

    private int calculateMatchPercentage(List<String> myInterests, List<String> otherInterests) {
        if (myInterests == null || otherInterests == null || myInterests.isEmpty()) return 0;
        int sharedCount = 0;
        for (String interest : myInterests) {
            if (otherInterests.contains(interest)) sharedCount++;
        }
        return (sharedCount * 100) / myInterests.size();
    }

    private void loadMap() {
        mMap.clear();
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            getUsersCallForLocation(latitude, longitude);
        } else {
            track.showSettingsAlert();
        }
    }

    private void getProfileCall(final View v) {
        if (user_id == null || user_id.isEmpty()) return;
        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                try {
                    user_image = object.optString("user_image", "");
                    user_name = object.optString("name", "Ja");
                    user_age = object.optString("age", "");
                    user_username = object.optString("username", "Ja");

                    myInterests.clear();
                    if (object.has("interests")) {
                        JSONArray arr = object.getJSONArray("interests");
                        for (int i = 0; i < arr.length(); i++) {
                            myInterests.add(arr.getString(i));
                        }
                    }

                    Glide.with(HomeActivity.this)
                            .load(user_image)
                            .placeholder(R.drawable.logo_1)
                            .into(profile_image);

                    drawMyOwnMarker();

                    if (mMap != null) {

                        loadMap();

                    }



                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {}
        });
    }

    private void getMatchedUserCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_matched_user(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude), ".300");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            if (!object.getString("match_percent").equalsIgnoreCase("0")) {
                                showMatchUser(object);
                            }
                        }
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    private void showMatchUser(JSONObject object) {
        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.setCanceledOnTouchOutside(false);
        View parentView = getLayoutInflater().inflate(R.layout.show_match_dialog, null);
        if (dialog.getWindow() != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            dialog.getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }
        dialog.setContentView(parentView);

        ImageView img_close = dialog.findViewById(R.id.img_close);
        ImageView img_user = dialog.findViewById(R.id.img_user);
        AppCompatTextView txt_name = dialog.findViewById(R.id.txt_name);
        AppCompatTextView txt_age = dialog.findViewById(R.id.txt_age);

        try {
            Glide.with(HomeActivity.this)
                    .load(object.getString("user_image"))
                    .placeholder(R.drawable.logo_1)
                    .into(img_user);
            txt_name.setText(object.getString("name"));
            txt_age.setText(object.getString("age") + " Years");
        } catch (Exception e) {
            e.printStackTrace();
        }

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        img_user.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(HomeActivity.this, MatchProfileActivity.class).putExtra("parent_id", object.getString("user_id")));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        dialog.show();
    }

    private void updateProfileInFirestore() {
        if (user_id == null || user_id.isEmpty()) return;

        Map<String, Object> updates = new HashMap<>();
        updates.put("lat", String.format("%.5f", latitude));
        updates.put("lng", String.format("%.5f", longitude));
        updates.put("last_active", com.google.firebase.firestore.FieldValue.serverTimestamp());

        // NOVÉ: Vyriešime názov mesta cez Geocoder priamo pri pohybe a zapíšeme ho do pola 'state'! [1]
        try {
            android.location.Geocoder geocoder = new android.location.Geocoder(HomeActivity.this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality(); // Získa názov mesta (napr. "Bratislava") [1]
                if (city != null && !city.isEmpty()) {
                    updates.put("state", city); // Uložíme mesto do 'state' [1]
                }
            }
        } catch (Exception e) {
            Log.e("MEETMEE_DEBUG", "Chyba zamerania mesta: " + e.getMessage());
        }



        FirestoreHelper.updateProfile(user_id, updates, new FirestoreHelper.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d("MEETMEE_DEBUG", "Poloha a mesto úspešne uložené.");
            }
            @Override
            public void onFailure(String errorMessage) {}
        });
    }


    private void mapZoom(Boolean status) {
        zoomCount = Integer.parseInt(txt_zCount.getText().toString().replace(" %", ""));
        if (status) {
            if (zoomCount < 100) {
                zoomCount = zoomCount + 5;
                zoomSize = zoomSize + 0.85f;
                txt_zCount.setText("" + zoomCount);
                CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
                mMap.animateCamera(location);
            }
        } else {
            if (zoomCount > 0) {
                zoomCount = zoomCount - 5;
                zoomSize = zoomSize - 0.85f;
                txt_zCount.setText("" + zoomCount);
                CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
                mMap.animateCamera(location);
            }
        }
    }

    private void loadKm(int i) {
        distance = Integer.parseInt(txt_km.getText().toString().replace(" km", ""));
        distance = distance + i;
        txt_km.setText(distance + " km");
        saveData(HomeActivity.this, "distance", "" + distance);
        isFirst = true;
        loadMap();
    }

    class MyInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {
        @Nullable
        @Override
        public View getInfoContents(@NonNull Marker marker) {
            View myContentsView = getLayoutInflater().inflate(R.layout.custom_info_contents, null);
            if (marker.getSnippet() != null) {
                try {
                    String data = marker.getSnippet();
                    JSONObject object = new JSONObject(data);

                    CircleImageView user_img = myContentsView.findViewById(R.id.user_image);
                    AppCompatTextView txt_name = myContentsView.findViewById(R.id.txt_name);
                    AppCompatTextView txt_distance = myContentsView.findViewById(R.id.txt_distance);
                    ProgressBar progress = myContentsView.findViewById(R.id.progress);

                    String img_url = object.getString("user_image");
                    txt_name.setText(object.getString("name") + " (" + object.getString("age") + ")");
                    txt_distance.setText(object.getString("distance") + " km");

                    Glide.with(HomeActivity.this)
                            .load(img_url)
                            .into(new CustomTarget<Drawable>() {
                                @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
                                @Override
                                public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                                    user_img.setImageDrawable(resource);
                                    progress.setVisibility(View.GONE);
                                    if (!TextUtils.equals(img_url, old_img)) {
                                        old_img = img_url;
                                        marker.showInfoWindow();
                                    }
                                }
                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {}
                            });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return myContentsView;
            }
            return null;
        }

        @Nullable
        @Override
        public View getInfoWindow(@NonNull Marker marker) {
            return null;
        }
    }

    public void moveVechile(final Marker myMarker, final Location finalPosition) {
        if (finalPosition == null || myMarker == null) {
            return;
        }

        final LatLng startPosition = myMarker.getPosition();
        final Handler handler = new Handler();
        final long start = SystemClock.uptimeMillis();
        final Interpolator interpolator = new AccelerateDecelerateInterpolator();
        final float durationInMs = 3000;
        final boolean hideMarker = false;

        handler.post(new Runnable() {
            long elapsed;
            float t;
            float v;

            @Override
            public void run() {
                elapsed = SystemClock.uptimeMillis() - start;
                t = elapsed / durationInMs;
                v = interpolator.getInterpolation(t);

                LatLng currentPosition = new LatLng(
                        startPosition.latitude * (1 - t) + (finalPosition.getLatitude()) * t,
                        startPosition.longitude * (1 - t) + (finalPosition.getLongitude()) * t);
                myMarker.setPosition(currentPosition);

                if (t < 1) {
                    handler.postDelayed(this, 16);
                } else {
                    if (hideMarker) {
                        myMarker.setVisible(false);
                    } else {
                        myMarker.setVisible(true);
                    }
                }
            }
        });

        latitude = new_latitude;
        longitude = new_longitude;
    }

    private void rotateMarker(final Marker marker, final float toRotation) {
        if (!isMarkerRotating) {
            final Handler handler = new Handler();
            final long start = SystemClock.uptimeMillis();
            final float startRotation = marker.getRotation();
            final long duration = 2000;
            final Interpolator interpolator = new LinearInterpolator();

            handler.post(new Runnable() {
                @Override
                public void run() {
                    isMarkerRotating = true;
                    long elapsed = SystemClock.uptimeMillis() - start;
                    float t = interpolator.getInterpolation((float) elapsed / duration);
                    float rot = t * toRotation + (1 - t) * startRotation;
                    float bearing = -rot > 180 ? rot / 2 : rot;
                    marker.setRotation(bearing);

                    if (t < 1.0) {
                        handler.postDelayed(this, 16);
                    } else {
                        isMarkerRotating = false;
                    }
                }
            });
        }
    }

    private double bearingBetweenLocations(LatLng latLng1, LatLng latLng2) {
        double dLon = (latLng2.longitude - latLng1.longitude);
        double y = Math.sin(dLon) * Math.cos(latLng2.latitude);
        double x = Math.cos(latLng1.latitude) * Math.sin(latLng2.latitude) - Math.sin(latLng1.latitude) * Math.cos(latLng2.latitude) * Math.cos(dLon);
        double brng = Math.toDegrees((Math.atan2(y, x)));
        brng = (360 - ((brng + 360) % 360));
        return brng;
    }

    private Bitmap getSquareMarkerBitmap(Bitmap bitmap, String name, String age, String subText) {
        float density = getResources().getDisplayMetrics().density;
        int w = (int) (60 * density);
        int h = (int) (85 * density); // Fixná výška 85dp [2]

        Bitmap output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setAntiAlias(true);

        // 1. Biele pozadie a ohraničenie
        paint.setColor(0xFFFFFFFF);
        canvas.drawRect(0, 0, w, h, paint);

        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setColor(0xFFCCCCCC);
        paint.setStrokeWidth(4);
        canvas.drawRect(0, 0, w, h, paint);

        // 2. Vyrezanie fotky do štvorca
        paint.setStyle(android.graphics.Paint.Style.FILL);
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap squarePhoto = Bitmap.createBitmap(bitmap, (bitmap.getWidth() - size) / 2, (bitmap.getHeight() - size) / 2, size, size);
        Bitmap scaledPhoto = Bitmap.createScaledBitmap(squarePhoto, w, w, true);
        canvas.drawBitmap(scaledPhoto, 0, 0, paint);

        // 3. Vykreslenie textov (ZMENŠENÉ písmo a posunuté viac doľava) [2]
        paint.setColor(0xFF222222);
        paint.setFakeBoldText(true);
        paint.setTextSize(9.5f * density); // Zmenšené z 11 na 9.5f! [2]

        // Orezanie dlhého mena
        String displayName = name != null ? name : "User";
        if (displayName.length() > 8) {
            displayName = displayName.substring(0, 6) + "..";
        }

        String ageText = (age != null && !age.isEmpty()) ? " (" + age + ")" : "";
        // Začíname na 5 * density (namiesto 8), čím získame viac miesta pre text [2]
        canvas.drawText(displayName + ageText, 5 * density, w + 14 * density, paint); // Meno (Vek) [2]

        // GPS súradnice pod tým
        paint.setColor(0xFF555555);
        paint.setTextSize(7.5f * density); // Zmenšené z 8 na 7.5f! [2]
        paint.setFakeBoldText(false);

        String gps = (subText != null && !subText.isEmpty()) ? subText : "locating... -";
        canvas.drawText(gps, 5 * density, w + 24 * density, paint); // GPS pod menom [2]

        return output;
    }




    private void showInterestMatchDialog(UsersResult user) {
        if (shownMatchPopups.contains(user.getUserId())) return;
        shownMatchPopups.add(user.getUserId());

        Map<String, Object> matchData = new HashMap<>();
        matchData.put("sender_id", user_id);
        matchData.put("receiver_id", user.getUserId());
        matchData.put("chat_message", "Match Detected! Let's start chatting.");
        matchData.put("type", "text");
        matchData.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("chats")
                .add(matchData)
                .addOnSuccessListener(documentReference -> Log.d("MEETMEE_DEBUG", "Match úspešne zapísaný do histórie."));

        Dialog dialog = new Dialog(HomeActivity.this);
        if (dialog.getWindow() != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            dialog.getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        // POUŽIJEME LAYOUT S PREKRÝVAJÚCIMI SA FOTKAMI! [2]
        View parentView = getLayoutInflater().inflate(R.layout.activity_match_profile, null);
        dialog.setContentView(parentView);

        ImageView match_partner_image = dialog.findViewById(R.id.match_partner_image);
        ImageView user_profile_image1 = dialog.findViewById(R.id.user_profile_image1);
        TextView tv_congratulation = dialog.findViewById(R.id.tv_congratulation);
        TextView details_tv2 = dialog.findViewById(R.id.details_tv2);
        TextView skip_tv = dialog.findViewById(R.id.skip_tv);
        Button Send_message_btn = dialog.findViewById(R.id.Send_message_btn);

        tv_congratulation.setText("100% MATCH!");
        details_tv2.setText("Congratulations! You have common interests.");

        // Načítame tvoju fotku [2]
        Glide.with(HomeActivity.this)
                .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)
                .placeholder(R.drawable.ic_camera_3)
                .circleCrop()
                .into(user_profile_image1);

        // Načítame fotku tvojho partnera [2]
        Glide.with(HomeActivity.this)
                .load(user.getUserImage() != null && !user.getUserImage().isEmpty() ? user.getUserImage() : R.drawable.logo_1)
                .placeholder(R.drawable.ic_camera_3)
                .circleCrop()
                .into(match_partner_image);

        if (skip_tv != null) skip_tv.setOnClickListener(v -> dialog.dismiss());
        if (Send_message_btn != null) {
            Send_message_btn.setText("Chat Now");
            Send_message_btn.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
                intent.putExtra("receiver_id", user.getUserId());
                intent.putExtra("name", user.getName());
                startActivity(intent);
                dialog.dismiss();
            });
        }
        dialog.show();
    }



    private void showProximityMatchDialog(UsersResult user) {
        if (shownMatchPopups.contains(user.getUserId())) return;
        shownMatchPopups.add(user.getUserId());

        Map<String, Object> matchData = new HashMap<>();
        matchData.put("sender_id", user_id);
        matchData.put("receiver_id", user.getUserId());
        matchData.put("chat_message", "Match Detected! Let's start chatting.");
        matchData.put("type", "text");
        matchData.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("chats")
                .add(matchData)
                .addOnSuccessListener(documentReference -> Log.d("MEETMEE_DEBUG", "Match úspešne zapísaný do histórie."));

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(HomeActivity.this);
        builder.setTitle("User Nearby!");
        builder.setMessage("You are near " + user.getName() + " (" + user.getAge() + " years)!\nInterests: " + user.getInterests());

        builder.setPositiveButton("Chat Now", (dialog, which) -> {
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", user.getUserId());
            intent.putExtra("name", user.getName());
            startActivity(intent);
        });
        builder.setNegativeButton("Later", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // SPUSTÍ NÁDHERNÝ POPUP PRI PRICHÁDZAJÚCEJ ŽIADOSTI O ČET! [1]
    private void showIncomingChatRequestDialog(UsersResult sender) {
        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.setCanceledOnTouchOutside(true);

        // Použijeme tvoj layout s dvoma prekrývajúcimi sa fotkami! [1]
        View parentView = getLayoutInflater().inflate(R.layout.activity_match_profile, null);
        dialog.setContentView(parentView);

        ImageView match_partner_image = dialog.findViewById(R.id.match_partner_image);
        ImageView user_profile_image1 = dialog.findViewById(R.id.user_profile_image1);
        TextView tv_congratulation = dialog.findViewById(R.id.tv_congratulation);
        TextView details_tv2 = dialog.findViewById(R.id.details_tv2);
        TextView skip_tv = dialog.findViewById(R.id.skip_tv);
        Button Send_message_btn = dialog.findViewById(R.id.Send_message_btn);

        // Prispôsobíme texty pre žiadosť o čet [1]
        tv_congratulation.setText("INCOMING CHAT REQUEST!");
        details_tv2.setText("User " + sender.getName() + " wants to chat with you!");

        // Nastavíme tlačidlá pre súhlas / odmietnutie [1]
        if (Send_message_btn != null) {
            Send_message_btn.setText("Accept Chat / Prijať");
            Send_message_btn.setOnClickListener(v -> {
                // Otvoríme priamy čet
                Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
                intent.putExtra("receiver_id", sender.getUserId());
                intent.putExtra("name", sender.getName());
                startActivity(intent);
                dialog.dismiss();
            });
        }

        if (skip_tv != null) {
            skip_tv.setText("Dismiss / Odmietnuť");
            skip_tv.setOnClickListener(v -> {
                dialog.dismiss(); // Len zatvorí okno
            });
        }

        // Načítame tvoju fotku do prvého kruhu (user_profile_image1) [1]
        Glide.with(HomeActivity.this)
                .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)
                .placeholder(R.drawable.ic_camera_3)
                .into(user_profile_image1);

        // Načítame fotku odosielateľa do druhého kruhu (match_partner_image) [1]
        Glide.with(HomeActivity.this)
                .load(sender.getUserImage() != null && !sender.getUserImage().isEmpty() ? sender.getUserImage() : R.drawable.logo_1)
                .placeholder(R.drawable.ic_camera_3)
                .into(match_partner_image);

        dialog.show();
    }


}
