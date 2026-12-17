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
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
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
import com.ambitious.meetmeeplus.Response.UsersResponse;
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

    private Marker currentlyOpenMarker = null;
    private CheckBox chk_info;
    private ImageView img_gps;
    private String old_img = "";
    private boolean isFirst = true;
    private Handler handler;
    private boolean isMarkerRotating = false;

    private List<String> myInterests = new ArrayList<>(); // Tvoje záujmy pre porovnanie

    private java.util.Set<String> shownMatchPopups = new java.util.HashSet<>();

    private android.location.LocationManager locationManager;
    private android.location.LocationListener locationListener;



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


        // 1. TU metódu iba voláme! (Definíciu odtiaľto úplne vymažte)

        getFirebaseToken();


        user_id = getData(this, "user_id", "");


        chk_info.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {

            @Override

            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                isFirst = true;

                loadMap();

            }

        });


        // 2. Spustíme testovací zápis do Firestore

        //createTestMeeting();

    }



    private void getFirebaseToken() {

        FirebaseMessaging.getInstance().getToken()

                .addOnCompleteListener(new OnCompleteListener<String>() {

                    @Override

                    public void onComplete(@NonNull Task<String> task) {

                        if (!task.isSuccessful()) {

                            Log.w("Error", "Fetching FCM registration token failed", task.getException());

                            return;

                        }

                        firebaseToken = task.getResult();

                        Log.e("Token", "" + firebaseToken);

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

            updateProfileInFirestore(); // Uloží polohu do Firestore hneď po zapnutí

        } else {

            track.showSettingsAlert();

        }

    }

    @Override

    protected void onPause() {

        super.onPause();

        // Vypneme GPS zameriavač, keď je aplikácia na pozadí (šetrí to 100% batérie!)

        if (locationManager != null && locationListener != null) {

            locationManager.removeUpdates(locationListener);

        }

    }



    private void locationUpdate() {
        try {
            locationManager = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);

            locationListener = new android.location.LocationListener() {
                @Override
                public void onLocationChanged(@NonNull android.location.Location location) {
                    new_latitude = location.getLatitude();
                    new_longitude = location.getLongitude();

                    Log.d("MEETMEE_DEBUG", "Nová poloha (reálny pohyb o > 3m): " + new_latitude + ", " + new_longitude);

                    latitude = new_latitude;
                    longitude = new_longitude;

                    // Okamžite posunieme marker na mape
                    if (myMarker != null) {
                        myMarker.setPosition(new LatLng(latitude, longitude));
                    }

                    // Zapíšeme novú polohu do Firestore
                    updateProfileInFirestore();
                }

                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {}
                @Override
                public void onProviderEnabled(@NonNull String provider) {}
                @Override
                public void onProviderDisabled(@NonNull String provider) {}
            };

            // REGISTRÁCIA ODBERU POLOHY:
            // - 10000 ms (10 sekúnd): Časová ochrana Spark planu (pri rýchlej jazde zapíše max raz za 10s)
            // - 3 metre: Zameriavač sa spustí IBA vtedy, ak sa reálne pohneš o 3 metre!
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
            // Ak stlačíš stredové tlačidlo (v XML ako chat_lyt), otvoríme Záujmy!
            //startActivity(new Intent(getApplicationContext(), ShowStatusActivity.class));

        } else if (view == paln_lyt) {
            startActivity(new Intent(getApplicationContext(), SubscriptionActivity.class));
        } else if (view == status_lyt) {
            startActivity(new Intent(getApplicationContext(), ShowStatusActivity.class));
            // Ak stlačíš ľavé tlačidlo (v XML ako status_lyt), otvoríme Čet!
            //startActivity(new Intent(getApplicationContext(), HistoryActivity.class));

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
        dialog.setContentView(parentView);

        EditText edt_distance = dialog.findViewById(R.id.edt_distance);

        Button btn_cancel = dialog.findViewById(R.id.btn_cancel);
        Button btn_submit = dialog.findViewById(R.id.btn_submit);


        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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

        // 1. Povieme mape, aby používala tvoje vlastné okienko s informáciami
        mMap.setInfoWindowAdapter(new MyInfoWindowAdapter());

        // 2. Vypneme dve otravné Google navigačné tlačidlá v pravom dolnom rohu
        mMap.getUiSettings().setMapToolbarEnabled(false);

        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.setPadding(0, 0, 0, 100);

        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {

            @Override

            public void onCameraIdle() {

                // Získame presný stred mapy, na ktorý sa používateľ pozera

                LatLng center = mMap.getCameraPosition().target;



                double centerLat = center.latitude;

                double centerLng = center.longitude;



                // Spustíme načítanie z Firestore pre tieto nové "stredové" súradnice!

                getUsersCallForLocation(centerLat, centerLng);

            }

        });


        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);
            rl_Loader.setVisibility(View.VISIBLE);
            getUsersCall(img_list);
            locationUpdate();
        } else {
            track.showSettingsAlert();
        }

        // 3. TU PO KLIKNUTÍ NA BUBLINU OTVORÍME NAŠE POMOCNÉ VÝBEROVÉ MENU!
        /*mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                otvorMenuPreUzivatela(marker); // <--- Volanie našej novej metódy
            }
        });*/

        // V onMapReady() nastavíme kliknutie PRIAMO NA FOTKU (marker)
        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {

            @Override

            public boolean onMarkerClick(@NonNull Marker marker) {

                String title = marker.getTitle() != null ? marker.getTitle() : "Bez mena";

                String snippet = marker.getSnippet();


                Log.d("MEETMEE_DEBUG", "Kliknuté na marker: " + title);

                Log.d("MEETMEE_DEBUG", "Snippet: " + snippet);


                if (snippet != null && !snippet.isEmpty()) {

                    android.widget.Toast.makeText(HomeActivity.this,

                            "LADENIE: Otváram menu pre: " + title,

                            android.widget.Toast.LENGTH_SHORT).show();

                    otvorMenuPreUzivatela(marker);

                } else {

                    // Ak je snippet prázdny, menu sa neotvorí

                    android.widget.Toast.makeText(HomeActivity.this,

                            "LADENIE CHYBA: Marker '" + title + "' nemá žiadne dáta (Snippet je null)!",

                            android.widget.Toast.LENGTH_LONG).show();

                }

                return true; // Zablokuje starú bublinu

            }

        });

    }

    private void getUsersCallForLocation(double centerLat, double centerLng) {
        FirestoreHelper.getUsersList(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> resultList) {
                if (mMap == null) return;

                mMap.clear(); // Vyčistíme mapu

                // 1. Nakreslíme najprv váš vlastný profil lokálne z GPS (vždy spoľahlivé!)
                drawMyOwnMarker();

                // 2. Vykreslíme ostatných používateľov
                for (UsersResult user : resultList) {
                    // Seba preskočíme, keďže sme sa nakreslili vyššie
                    if (user.getUserId().equalsIgnoreCase(user_id)) continue;
                    if (user.getLat() == null || user.getLng() == null) continue;

                    try {
                        double userLat = Double.parseDouble(user.getLat());
                        double userLng = Double.parseDouble(user.getLng());

                        float[] results = new float[1];
                        android.location.Location.distanceBetween(centerLat, centerLng, userLat, userLng, results);
                        float distanceInKm = results[0] / 1000;

                        // Použijeme vašu reálne nastavenú premennú distance (napr. 402 km)!
                        if (distanceInKm <= distance) {
                            LatLng userLatLng = new LatLng(userLat, userLng);
                            addCustomMarker(userLat, userLng, user.getUserImage(), user.getName(), String.format("%.0f km", distanceInKm), new Gson().toJson(user));
                        }
                    } catch (NumberFormatException e) {
                        Log.e("HomeActivity", "Chyba pri prevode súradníc", e);
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("HomeActivity", "Nepodarilo sa načítať používateľov: " + errorMessage);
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
                                String shortGps = String.format("GPS: %.3f, %.3f", latitude, longitude);

                                if (style.equalsIgnoreCase("edge")) {
                                    finalMarker = getSquareMarkerBitmap(resource, "Ja", user_age, shortGps);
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

            // Bezpečne skontrolujeme oba formáty ID (s podčiarnikom aj bez)
            String tempId = object.optString("user_id", "");
            if (tempId.isEmpty()) {
                tempId = object.optString("userId", "");
            }

            final String parentId = tempId;
            final String userName = object.optString("name", "Užívateľ");

            if (parentId.isEmpty()) {
                android.widget.Toast.makeText(HomeActivity.this, "LADENIE CHYBA: V snipete chýba ID používateľa!", android.widget.Toast.LENGTH_LONG).show();
                return;
            }

            String[] options = {"Zobraziť profil", "Spustiť čet"};
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(HomeActivity.this);
            builder.setTitle("Čo chcete urobiť s " + userName + "?");
            builder.setItems(options, new android.content.DialogInterface.OnClickListener() {
                @Override
                public void onClick(android.content.DialogInterface dialog, int which) {
                    if (which == 0) {
                        // --- 1. MOŽNOSŤ: ZOBRAZIŤ PROFIL ---
                        if (parentId.equals(user_id)) {
                            // Ak si klikol na seba ("Ja"), otvoríme tvoj krásny profil (MyProfileActivity)
                            Intent intent = new Intent(HomeActivity.this, MyProfileActivity.class);
                            startActivity(intent);
                        } else {
                            // Ak na niekoho iného, otvoríme MatchProfileActivity
                            Intent intent = new Intent(HomeActivity.this, MatchProfileActivity.class);
                            intent.putExtra("parent_id", parentId);
                            startActivity(intent);
                        }
// Nájdi toto v otvorMenuPreUzivatela() a prepíš HistoryActivity na ChatActivity:

                    } else if (which == 1) {

                        // --- 2. MOŽNOSŤ: SPUSTIŤ ČET PRIAMO S POUŽÍVATEĽOM ---

                        Intent intent = new Intent(HomeActivity.this, ChatActivity.class); // <--- SEM DOPÍŠ ChatActivity namiesto HistoryActivity!

                        intent.putExtra("receiver_id", parentId);

                        intent.putExtra("name", userName);

                        startActivity(intent);

                    }

                }
            });
            builder.show();
        } catch (Exception e) {
            android.widget.Toast.makeText(HomeActivity.this, "LADENIE DIALÓG CHYBA: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }






    private void getUsersCall(final View v) {

        rl_Loader.setVisibility(View.VISIBLE);


        com.ambitious.meetmeeplus.App.FirestoreHelper.getUsersList(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<List<UsersResult>>() {

            @Override

            public void onSuccess(List<UsersResult> resultList) {

                rl_Loader.setVisibility(View.GONE);

                list = resultList;

                if (mMap != null) {

                    mMap.clear(); // Vyčistíme staré markery


                    // --- 1. TU PRIDÁME TVOJ VLASTNÝ MARKER NASPÄŤ ---

                    if (latitude != null && longitude != null) {

                        try {

                            // Vytvoríme JSON s tvojimi údajmi pre tvoje vlastné Info Window okno

                            final JSONObject myData = new JSONObject();

                            myData.put("name", user_name);

                            myData.put("age", user_age);

                            myData.put("distance", String.format("GPS: %.4f, %.4f", latitude, longitude));

                            myData.put("user_image", user_image != null ? user_image : "");

                            myData.put("user_id", user_id); // <--- TENTO RIADOK TU DOPÍŠ!
                            //myData.put("user_id", "1797203513177"); // <--- TENTO RIADOK TU DOPÍŠ!




                            // Načítame tvoju fotku a prerobíme ju na kruhový marker

                             Glide.with(HomeActivity.this)

                                    .asBitmap()

                                    .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)

                                    .into(new CustomTarget<Bitmap>() {

                                        // Prepíš vnútro Glide úspešného načítania v getUsersCall():
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            // 1. Načítame voľbu z nastavení
                                            String style = getData(HomeActivity.this, "marker_style", "edge");
                                            Bitmap finalMarker;
                                            String shortGps = String.format("GPS: %.3f, %.3f", latitude, longitude);

                                            // 2. Podľa voľby vygenerujeme buď kruh, alebo tvoj nový štvorec s textom!
                                            if (style.equalsIgnoreCase("edge")) {
                                                finalMarker = getSquareMarkerBitmap(resource, "Ja", user_age, shortGps);
                                            } else {
                                                finalMarker = getCircularBitmap(resource);
                                            }

                                            myMarker = mMap.addMarker(new MarkerOptions()
                                                    .position(new LatLng(latitude, longitude))
                                                    .snippet(myData.toString())
                                                    .title("Ja")
                                                    .icon(BitmapDescriptorFactory.fromBitmap(finalMarker))); // <--- Použije správny štýl!
                                        }



                                        @Override

                                        public void onLoadCleared(@Nullable Drawable placeholder) {}

                                    });

                        } catch (Exception e) {

                            e.printStackTrace();

                        }

                    }



// --- 2. VYKRESLENIE OSTATNÝCH POUŽÍVATEĽOV (S VÝPOČTOM ZHODY) ---
                    if (list != null) {
                        for (int i = 0; i < list.size(); i++) {
                            String uLat = list.get(i).getLat();
                            String uLng = list.get(i).getLng();

                            if (uLat != null && uLng != null && !uLat.isEmpty() && !uLng.isEmpty()) {
                                try {
                                    double lat = Double.parseDouble(uLat);
                                    double lng = Double.parseDouble(uLng);

                                    // 1. Získame záujmy tohto konkrétneho používateľa z Firestore
                                    List<String> otherInterests = list.get(i).getInterests();

                                    // 2. Vypočítame percentuálnu zhodu s tvojimi záujmami
                                    int matchPercent = calculateMatchPercentage(myInterests, otherInterests);

                                    // --- SEM PRIDAJ TENTO NOVÝ BLOK PRE 100% POPUP ---

                                    if (matchPercent == 100) {

                                        showInterestMatchDialog(list.get(i)); // Vyvolá popup pre 100% zhodu!

                                    }


                                    // 3. Ak máte aspoň 1 spoločný záujem, ukážeme zhodu, inak vzdialenosť v km
                                    String textToShow = matchPercent > 0
                                            ? "Match " + matchPercent + "%"
                                            : list.get(i).getDistance() + " km";

                                    // 4. Vykreslíme okrúhly marker s textom zhody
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

            private void showInterestMatchDialog(UsersResult user) {
                if (shownMatchPopups.contains(user.getUserId())) return; // Poistka proti opakovaniu
                shownMatchPopups.add(user.getUserId());

                // Tento kód doplň priamo do showInterestMatchDialog a showProximityMatchDialog pri úspešnom matchi:
                Map<String, Object> matchData = new HashMap<>();
                matchData.put("sender_id", user_id);
                matchData.put("receiver_id", user.getUserId());
                matchData.put("chat_message", "Match Detected! Let's start chatting."); // Prvá uvítacia správa [1]
                matchData.put("type", "text");
                matchData.put("timestamp", System.currentTimeMillis());

                FirebaseFirestore.getInstance().collection("chats")
                        .add(matchData)
                        .addOnSuccessListener(documentReference -> Log.d("MEETMEE_DEBUG", "Match úspešne zapísaný do histórie."));


                // Na tento správny kód (odkaz na HomeActivity):

                android.app.Dialog dialog = new android.app.Dialog(HomeActivity.this); // <--- Zmena na HomeA
                dialog.setContentView(R.layout.show_match_dialog); // Tvoj pekný xml layout pre match

                // Nastavenie textu v popup okne
                TextView txt_title = dialog.findViewById(R.id.txt_name); // Alebo tvoje ID textu
                txt_title.setText("You have 100% match with " + user.getName() + "!");

                dialog.findViewById(R.id.img_user).setOnClickListener(v -> {
                    // Otvorí priamy čet
                    // Na správny čistý kód (v oboch metódach):

                    Intent intent = new Intent(HomeActivity.this, ChatActivity.class); // <--- Vymaž [1]!
                    intent.putExtra("receiver_id", user.getUserId());
                    intent.putExtra("name", user.getName());
                    startActivity(intent);
                    dialog.dismiss();
                });
                dialog.show();
            }

            @Override

            public void onFailure(String errorMessage) {

                rl_Loader.setVisibility(View.GONE);

                Log.e("HomeActivity", "Failed to fetch users from Firestore: " + errorMessage);

            }

        });



    }


    private Marker addCustomMarker(double latitude, double longitude, String image, String name, String distance, String data) {

        LatLng latLng = new LatLng(latitude, longitude);

        Bitmap imageBitmap = createStoreMarker(image, name, distance);


        // Vždy priradíme snippet(data) a title(name)

        Marker marker = mMap.addMarker(new MarkerOptions()

                .position(latLng)

                .snippet(data) // <--- KRUCIALNY RIADOK pre prenos dát!

                .title(name)

                .icon(BitmapDescriptorFactory.fromBitmap(imageBitmap)));



        return marker;

    }



    private Bitmap createStoreMarker(String image, String name, String distance) {
        Bitmap bitmap = null;
        try {
            View markerLayout = getLayoutInflater().inflate(R.layout.view_custom_marker, null);

            ImageView markimage = markerLayout.findViewById(R.id.markimage);
            TextView txt_name = (TextView) markerLayout.findViewById(R.id.txt_name);
            TextView txt_distance = (TextView) markerLayout.findViewById(R.id.txt_distance);
            try {

                txt_name.setText(name);
                txt_distance.setText(distance);

                Glide.with(HomeActivity.this)
                        .load(image)
                        .into(markimage);

            } catch (Exception e) {
                e.printStackTrace();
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
        // 1. Zistíme menší rozmer, aby sme vyrezali dokonalý štvorec zo stredu
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int size = Math.min(width, height);

        // Vypočítame začiatok orezu tak, aby bola tvár presne v strede
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        // Vytvoríme štvorcový obrázok zo stredu pôvodného obdĺžnika
        Bitmap squareBitmap = Bitmap.createBitmap(bitmap, x, y, size, size);

        // 2. Nastavíme cieľovú veľkosť kruhu na mape (90px je o niečo menší a elegantnejší kruh)
        int targetSize = 90;
        Bitmap output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final android.graphics.Paint paint = new android.graphics.Paint();
        final android.graphics.Rect rect = new android.graphics.Rect(0, 0, targetSize, targetSize);

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(0xff424242);

        // Nakreslíme dokonalý kruh
        float r = targetSize / 2f;
        canvas.drawCircle(r, r, r, paint);

        // Maskovanie - orezanie do kruhu
        paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));

        // Zmenšíme náš štvorcový výrez na cieľových 90x90 a vykreslíme ho do kruhu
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

    //-------------------------------------------------------------

    private void loadMap() {
        mMap.clear();
        Log.e("Map clear--->", "onMapReady");
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

        } else {
            track.showSettingsAlert();
        }
        getUsersCall(img_list);
    }

    private void getProfileCall(final View v) {
        if (user_id == null || user_id.isEmpty()) return;
        com.ambitious.meetmeeplus.App.FirestoreHelper.getUserProfile(user_id, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                try {
                    user_image = object.optString("user_image", "");

                    // --- TU ULOŽÍME MENO A VEK Z FIRESTORE ---
                    user_name = object.optString("name", "Ja");
                    user_age = object.optString("age", "");

                    // Pridaj toto vnútri onSuccess() v getProfileCall():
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
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("HomeActivity", "Failed to fetch profile: " + errorMessage);
            }
        });
    }

    private void getMatchedUserCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_matched_user(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude), ".300");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            Log.e("Get Profile", "---->Success");
                            if (!object.getString("match_percent").equalsIgnoreCase("0")) {
                                showMatchUser(object);
                            }
                        } else {
                            //  CustomSnakbar.showErrorSnakabar(HomeActivity.this, v, object.getString("result"));
                        }
                    } else {
                        CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.connection_error));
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

        com.ambitious.meetmeeplus.App.FirestoreHelper.updateProfile(user_id, updates, new com.ambitious.meetmeeplus.App.FirestoreHelper.FirestoreCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Log.d("MEETMEE_DEBUG", "Poloha úspešne uložená do Firestore.");
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("MEETMEE_DEBUG", "Chyba aktualizácie polohy vo Firestore: " + errorMessage);
            }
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

                    Log.e("data", "--->" + data);

                    JSONObject object = new JSONObject(data);

                    CircleImageView user_img = ((CircleImageView) myContentsView.findViewById(R.id.user_image));
                    AppCompatTextView txt_name = ((AppCompatTextView) myContentsView.findViewById(R.id.txt_name));
                    AppCompatTextView txt_distance = ((AppCompatTextView) myContentsView.findViewById(R.id.txt_distance));
                    ProgressBar progress = ((ProgressBar) myContentsView.findViewById(R.id.progress));

                    String img_url = object.getString("user_image");

                    txt_name.setText(object.getString("name") + " (" + object.getString("age") + ")");
                    txt_distance.setText(object.getString("distance") + " km");

                    Log.e("img_url", "--> " + img_url);


                    Glide.with(HomeActivity.this)
                            .load(img_url)
                            .into(new CustomTarget<Drawable>() {
                                @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
                                @Override
                                public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                                    //user_img.setBackground(resource);
                                    user_img.setImageDrawable(resource);
                                    progress.setVisibility(View.GONE);
                                    if (!TextUtils.equals(img_url, old_img)) {
                                        old_img = img_url;
                                        marker.showInfoWindow();
                                    }
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {

                                }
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
                // Calculate progress using interpolator
                elapsed = SystemClock.uptimeMillis() - start;
                t = elapsed / durationInMs;
                v = interpolator.getInterpolation(t);

                LatLng currentPosition = new LatLng(
                        startPosition.latitude * (1 - t) + (finalPosition.getLatitude()) * t,
                        startPosition.longitude * (1 - t) + (finalPosition.getLongitude()) * t);
                myMarker.setPosition(currentPosition);
                // myMarker.setRotation(finalPosition.getBearing());


                // Repeat till progress is completeelse
                if (t < 1) {
                    // Post again 16ms later.
                    handler.postDelayed(this, 16);
                    // handler.postDelayed(this, 100);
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
                        // Post again 16ms later.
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

    private Bitmap getSquareMarkerBitmap(Bitmap bitmap, String name, String age, String gps) {
// Výpočet veľkosti na základe hustoty aktuálneho displeja (dp) [1]
        float density = getResources().getDisplayMetrics().density;
        int w = (int) (60 * density);  // Šírka sa plynule prispôsobí obom displejom [1]
        int h = (int) (85 * density);  // Výška sa plynule prispôsobí obom displejom [1]

        Bitmap output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setAntiAlias(true);

        // 1. Biele pozadie a výraznejšie ohraničenie
        paint.setColor(0xFFFFFFFF);
        canvas.drawRect(0, 0, w, h, paint);

        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setColor(0xFFCCCCCC); // Výraznejší sivý okraj
        paint.setStrokeWidth(4);    // Hrubšie ohraničenie (z 3 na 4)
        canvas.drawRect(0, 0, w, h, paint);

        // 2. Orezanie a vykreslenie väčšej fotky (štvorec 160x160)
        paint.setStyle(android.graphics.Paint.Style.FILL);
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap squarePhoto = Bitmap.createBitmap(bitmap, (bitmap.getWidth() - size) / 2, (bitmap.getHeight() - size) / 2, size, size);
        Bitmap scaledPhoto = Bitmap.createScaledBitmap(squarePhoto, w, w, true);
        canvas.drawBitmap(scaledPhoto, 0, 0, paint);

        // 3. Vykreslenie podstatne väčšieho textu (Meno + Vek a GPS)
        paint.setColor(0xFF222222); // Kontrastnejšia čierna farba
        paint.setTextSize(15);      // Výrazne zväčšené písmo (z 11 na 15)
        paint.setFakeBoldText(true);
        canvas.drawText(name + " (" + age + ")", 8, w + 22, paint);

        paint.setColor(0xFF555555); // Kontrastnejšia sivá pre GPS súradnice
        paint.setTextSize(11);      // Výrazne zväčšené písmo (z 9 na 11)
        paint.setFakeBoldText(false);
        canvas.drawText(gps, 8, w + 44, paint);

        return output;
    }



    /*
    private void createTestMeeting() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> meeting = new HashMap<>();
        meeting.put("title", "Prvé automatické stretnutie");
        meeting.put("location", "Bratislava, Slovensko");
        meeting.put("participants_count", 1);

        db.collection("users")
                .add(meeting)
                .addOnSuccessListener(documentReference -> {
                    android.util.Log.d("FirestoreSuccess", "Úspech! Kolekcia bola vytvorená. ID dokumentu: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("FirestoreError", "Chyba pri automatickom zápise", e);
                });
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

     */

    private void showInterestMatchDialog(UsersResult user) {
        if (shownMatchPopups.contains(user.getUserId())) return; // Poistka proti opakovaniu
        shownMatchPopups.add(user.getUserId());

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.show_match_dialog); // Tvoj pekný xml layout pre match

        // Nastavenie textu v popup okne
        TextView txt_title = dialog.findViewById(R.id.txt_name); // Alebo tvoje ID textu
        txt_title.setText("You have 100% match with " + user.getName() + "!");

        dialog.findViewById(R.id.img_user).setOnClickListener(v -> {
            // Otvorí priamy čet
            Intent intent = new Intent(HomeActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", user.getUserId());
            intent.putExtra("name", user.getName());
            startActivity(intent);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void showProximityMatchDialog(UsersResult user) {
        if (shownMatchPopups.contains(user.getUserId())) return; // Poistka
        shownMatchPopups.add(user.getUserId());

        // Tento kód doplň priamo do showInterestMatchDialog a showProximityMatchDialog pri úspešnom matchi:
        Map<String, Object> matchData = new HashMap<>();
        matchData.put("sender_id", user_id);
        matchData.put("receiver_id", user.getUserId());
        matchData.put("chat_message", "Match Detected! Let's start chatting."); // Prvá uvítacia správa [1]
        matchData.put("type", "text");
        matchData.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("chats")
                .add(matchData)
                .addOnSuccessListener(documentReference -> Log.d("MEETMEE_DEBUG", "Match úspešne zapísaný do histórie."));


        // Na tento správny kód:

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(HomeActivity.this); // <--- Zmena na HomeActivity.this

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


}