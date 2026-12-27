package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Location;
//import android.location.LocationRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.App.MyBounceInterpolator;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.VisibleRegion;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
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

import com.google.android.gms.location.LocationRequest; // pre Google LocationRequest

import androidx.appcompat.app.AlertDialog;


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

    // Poistka pre zobrazené okná blízkosti (proximity)
    private java.util.Set<String> shownProximityPopups = new java.util.HashSet<>();

    private android.location.LocationManager locationManager;
    private android.location.LocationListener locationListener;

    private String user_username = "Ja";

    private long lastWriteTime = 0;

    private boolean isWifiToastShown = false; // Poistka proti spamovaniu Toast správami

    // Pridaj k ostatným private premenným hore v súbore:
    private Handler heartbeatHandler;
    private Runnable heartbeatRunnable;

    private String user_city = "";

    private com.google.firebase.firestore.ListenerRegistration chatListener;
    private long appStartTime;

    private com.google.firebase.firestore.ListenerRegistration matchesListener;
    private long matchesStartTime;

    private List<Marker> activeMarkers = new ArrayList<>();

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Location lastSavedLocation = null;
    private Marker myCurrentLocationMarker = null;
    private FirebaseFirestore db;

    private AlertDialog activeDialog; // ⬅️ Pridaj na vrch triedy pod ostatné premenné

    private String myName = "Ja";
    private int myAge = 0;
    private String myCity = "";

    private boolean hasSavedPreciseLocationSinceStop = false;

    private List<UsersResult> lastUsersList = new ArrayList<>();


    private Map<String, Marker> activeMarkersMap = new java.util.HashMap<>();

    private boolean hasGpsLock = false;

    private Button btn2d, btn3d, btnSat;

    private boolean isInitialLoad = true; // Ignoruje staré matches pri štarte

    private boolean isInitialChatLoad = true;

    private com.google.firebase.firestore.ListenerRegistration usersListener; // Pridaj na vrch triedy pod ostatné ListenerRegistratio

    private boolean isFirstPreciseLock = true; // 🛠️ Sleduje prvé presné zameranie po prebudení

    private android.speech.tts.TextToSpeech tts;



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // 🛠️ INICIALIZÁCIA APP CHECK DEBUG PROVIDERA

        com.google.firebase.appcheck.FirebaseAppCheck firebaseAppCheck =

                com.google.firebase.appcheck.FirebaseAppCheck.getInstance();



        firebaseAppCheck.installAppCheckProviderFactory(

                com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory.getInstance()

        );

        // VYNÚTENIE STABILNÉHO VYKRESLOVAČA PRE SAMSUNG GRAPHICS

        com.google.android.gms.maps.MapsInitializer.initialize(

                getApplicationContext(),

                com.google.android.gms.maps.MapsInitializer.Renderer.LEGACY,

                renderer -> android.util.Log.d("MapsInitializer", "Spustený: " + renderer.name())

        );


        // 1. Načítanie lokálneho ID

        user_id = getData(this, "user_id", "");


        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<org.json.JSONObject>() {
            @Override
            public void onSuccess(org.json.JSONObject result) {
                // Načítame tvoje skutočné dáta z databázy (používame optString, aby to nepadlo, ak pole chýba)
                myName = result.optString("username", "Ja"); // alebo "name"
                myAge = result.optInt("age", 0);
                myCity = result.optString("city", "");

                // Ak už mapa beží a marker existuje, hneď ho prekreslíme novými dátami
                if (myCurrentLocationMarker != null) {
                    Bitmap myBitmap = createCustomMarkerBitmap(myName, myAge, myCity);
                    myCurrentLocationMarker.setIcon(BitmapDescriptorFactory.fromBitmap(myBitmap));
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                android.util.Log.e("HomeActivity", "Chyba načítania profilu: " + errorMessage);
            }
        });


        // 2. Overenie reálneho prihlásenia vo Firebase Auth [2]

        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();


        // POISTKA: Ak chýba ID, ALEBO ak používateľ nie je prihlásený vo Firebase, presmeruj na Login! [2]

        if (user_id == null || user_id.isEmpty() || currentUser == null) {


            // Pre istotu vyčistíme neplatné SharedPref dáta a odhlásime Firebase [2]

            saveData(this, "user_id", "");

            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();


            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();

            return; // Zastaví ďalší priebeh onCreate

        }


        // --- AK SI PRIHLÁSENÝ, KÓD POKRAČUJE SEM (tvoj pôvodný kód): ---

        setContentView(R.layout.activity_home);

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location currentLocation = locationResult.getLastLocation();
                if (currentLocation == null) return;
                if (mMap == null) return;

                double myLat = currentLocation.getLatitude();
                double myLng = currentLocation.getLongitude();
                LatLng myLatLng = new LatLng(myLat, myLng);

                if (myMarker != null) {
                    myMarker.setPosition(myLatLng);
                }

                //boolean isPreciseGPS = currentLocation.getAccuracy() <= 50;

                // 🛠️ INTELIGENTNÝ GPS SENSOR CHECK [1]

                boolean hasGpsSensor = getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_LOCATION_GPS);

                boolean isPreciseGPS = currentLocation.getAccuracy() <= 50;


                // Ak zariadenie MÁ GPS, ale signál je nepresný (výpadok/Wi-Fi), ignorujeme zápis a držíme posledné GPS [1]

                if (hasGpsSensor && !isPreciseGPS) {

                    android.util.Log.d("HomeActivity", "Ignorujem nepresný Wi-Fi signál. Držíme poslednú známu GPS polohu z databázy.");

                    return;

                }


                // Ak zariadenie nemá GPS senzor, táto podmienka sa preskočí a povolí sa Wi-Fi ako fallback [1]

                if (isPreciseGPS) {

                    hasGpsLock = true;

                    FirestoreHelper.updateOnlineStatus(user_id, true);


                    if (isFirstPreciseLock) {

                        isFirstPreciseLock = false;

                        latitude = myLat;

                        longitude = myLng;

                        getUsersCallForLocation(myLat, myLng);

                    }

                }


                // PRVÝ ŠTART / INŠTALÁCIA (Condition 5)
                if (lastSavedLocation == null) {
                    lastSavedLocation = currentLocation;
                    saveLocationToFirestore(myLat, myLng);
                    getUsersCallForLocation(myLat, myLng);
                    return;
                }

                float distanceMoved = lastSavedLocation.distanceTo(currentLocation);

                // SEDÍME NA MIESTE (< 3m) (Condition 6)
                if (distanceMoved < 3) {
                    if (isPreciseGPS && !hasSavedPreciseLocationSinceStop) {
                        hasSavedPreciseLocationSinceStop = true;
                        lastSavedLocation = currentLocation;
                        saveLocationToFirestore(myLat, myLng);
                        getUsersCallForLocation(myLat, myLng);
                        android.util.Log.d("HomeActivity", "Zastavenie zistené. Posielam jeden finálny GPS zápis.");
                    }
                    return;
                }

                // HÝBEME SA (> 3m) (Condition 7)
                hasSavedPreciseLocationSinceStop = false;

                float speedKmH = currentLocation.getSpeed() * 3.6f;
                boolean shouldUpdate = false;

                if (speedKmH < 50) {
                    shouldUpdate = true;
                } else if (speedKmH >= 50 && speedKmH < 150) {
                    if (distanceMoved >= 50) shouldUpdate = true;
                } else if (speedKmH >= 150) {
                    if (distanceMoved >= 200) shouldUpdate = true;
                }

                if (shouldUpdate) {
                    lastSavedLocation = currentLocation;
                    saveLocationToFirestore(myLat, myLng);
                    getUsersCallForLocation(myLat, myLng);
                }
            }
        };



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

        // Spustenie počúvania matches pre tvoje prihlásené UID hneď po načítaní aplikácie

        //String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();


        //String myUid = matchId.replace(user_id, "").replace("_", ""); // Použijeme už existujúcu premennú user_id


        //listenToMatches(myUid);
        listenToMatches(user_id);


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

                        // 🛠️ KĽÚČOVÁ OPRAVA: Zapíšeme získaný token priamo do Firestore k tvojmu profilu! [1.2]
                        if (user_id != null && !user_id.isEmpty()) {
                            FirebaseFirestore.getInstance().collection("users").document(user_id)
                                    .update("firebase_token", firebaseToken)
                                    .addOnSuccessListener(aVoid -> Log.d("HomeActivity", "FCM Token successfully saved to Firestore!"))
                                    .addOnFailureListener(e -> Log.e("HomeActivity", "Failed to save FCM Token: " + e.getMessage()));
                        }
                    }
                });
    }


    // V HomeActivity.java v metóde onResume():

    @Override
    protected void onResume() {
        super.onResume();

        Intent serviceIntent = new Intent(this, com.ambitious.meetmeeplus.Service.LocationService.class);
        stopService(serviceIntent);


        // 1. NEPRIESTRELNÁ POISTKA: Ak po odhlásení chýba ID, okamžite vypni mapu!

        user_id = getData(this, "user_id", "");

        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();


        if (user_id == null || user_id.isEmpty() || currentUser == null) {

            saveData(this, "user_id", "");

            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();


            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();

            return; // Zastaví vykonávanie zvyšku onResume()!

        }


        // 1. ZÁLOHA SÚRADNÍC: Najprv rýchlo načítame súradnice, aby neboli null!
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
        }

        // 2. Bezpečne načítame profil
        getProfileCall(txt_km);

        //updateProfileInFirestore();

        startHeartbeat();
        startChatListener();
        startMatchesListener();

        // Vynútime jeden nový čistý zápis pri prebudení
        lastSavedLocation = null;
        hasSavedPreciseLocationSinceStop = false;
        isFirstPreciseLock = true; // 🛠️ VYRESETUJEME PRÍZNAK PRI PREBUDENÍ [1]

        // OKAMŽITÝ JEDNORAZOVÝ ZÁPIS PRI PREBUDENÍ / ODMINIMALIZOVANÍ
        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null && location.getAccuracy() <= 50) {
                    double myLat = location.getLatitude();
                    double myLng = location.getLongitude();
                    if (myLat != 0.0 && myLng != 0.0) {
                        saveLocationToFirestore(myLat, myLng);
                        FirestoreHelper.updateOnlineStatus(user_id, true);
                    }
                }
            });
        } catch (SecurityException ignored) {}

        if (mMap != null) {
            listenToFirestoreUsers();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopHeartbeat(); // Spusti späť
        stopChatListener(); // Spusti späť (ZABRÁNI PÁDOM!)
        stopMatchesListener(); // Spusti späť (ZABRÁNI PÁDOM!)

        // JEDNORAZOVÝ ZÁPIS PRED USPÁVANÍM GPS (Condition 1, 3)
        if (latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0 && hasGpsLock) {
            saveLocationToFirestore(latitude, longitude);
        }

        // 🛠️ OPRAVA: Bezpečné spustenie služby s try-catch poistkou proti pádu na pozadí! [1.1]

        try {

            Intent serviceIntent = new Intent(this, com.ambitious.meetmeeplus.Service.LocationService.class);

            androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent);

        } catch (Exception e) {

            android.util.Log.e("HomeActivity", "Foreground service start blocked by OS: " + e.getMessage());

        }


        // AK CHCEŠ, ABY ŤA VIDELI ONLINE: Zakomentuj zhadzovanie statusu na false!
        // FirestoreHelper.updateOnlineStatus(user_id, false);

        if (usersListener != null) {
            usersListener.remove(); // Spusti späť pre úsporu dát
            usersListener = null;
        }

    }



    // V HomeActivity.java úplne prepíš metódu locationUpdate() na toto:
    /*
    private void locationUpdate() {
        try {
            locationManager = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);

            locationListener = new android.location.LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();

                    // AK POLOHA PRIŠLA Z WIFI (Siete) A TOAST SME EŠTE NEUKÁZALI: [1]

                    if (myMarker != null) {
                        myMarker.setPosition(new LatLng(latitude, longitude));
                    }

                    // KĽÚČOVÝ FIX: Keď zameriame novú polohu, stiahneme pre ňu používateľov a skryjeme loader! [1, 2]

                    getUsersCallForLocation(latitude, longitude);

                    callUpdateLocation(latitude, longitude);
                }

                @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
                @Override public void onProviderEnabled(@NonNull String provider) {}
                @Override public void onProviderDisabled(@NonNull String provider) {}
            };

            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                // Satelitné GPS (vhodné vonku)
                if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(android.location.LocationManager.GPS_PROVIDER, 1000, 1, locationListener);
                }

                // Sieťový fallback (Wi-Fi/vysielače - vhodné do izby)
                if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(android.location.LocationManager.NETWORK_PROVIDER, 1000, 1, locationListener);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */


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

        btn2d = findViewById(R.id.btn_2d);
        btn3d = findViewById(R.id.btn_3d);
        btnSat = findViewById(R.id.btn_sat);

        btn2d.setOnClickListener(this);
        btn3d.setOnClickListener(this);
        btnSat.setOnClickListener(this);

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
            /*zoomSize = 16.75f;        --  2D mapa
            txt_zCount.setText("75");
            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);*/

            // Vycentrovanie s podržaním 3D náklonu

            com.google.android.gms.maps.model.CameraPosition cameraPosition =

                    new com.google.android.gms.maps.model.CameraPosition.Builder()

                            .target(new LatLng(latitude, longitude))

                            .zoom(zoomSize)

                            .tilt(45f)

                            .build();

            mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

        } else if (view == btn2d) {
            if (mMap != null) {

                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

                com.google.android.gms.maps.model.CameraPosition cameraPosition =

                        new com.google.android.gms.maps.model.CameraPosition.Builder(mMap.getCameraPosition())

                                .tilt(0f) // 2D pohľad bez náklonu

                                .build();

                mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

            }

        } else if (view == btn3d) {
            if (mMap != null) {

                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

                com.google.android.gms.maps.model.CameraPosition cameraPosition =

                        new com.google.android.gms.maps.model.CameraPosition.Builder(mMap.getCameraPosition())

                                .tilt(45f) // 3D pohľad s náklonom 45°

                                .build();

                mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

            }

        } else if (view == btnSat) {
            if (mMap != null) {

                // HYBRID zobrazí satelitné snímky aj s názvami ulíc a miest

                mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);

            }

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

        // Vynútené vypnutie otravného Google kruhu a modrej bodky [2.1]
        // OPRAVENÉ: Pridaný chýbajúci catch blok!
        try {
            mMap.setMyLocationEnabled(false);
        } catch (SecurityException ignored) {
        }

        mMap.setInfoWindowAdapter(new MyInfoWindowAdapter());
        mMap.getUiSettings().setMapToolbarEnabled(false);

        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        // Dočasne zmeň typ mapy na satelitnú:
        //mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);


        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.setPadding(0, 0, 0, 100);

        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                LatLng center = mMap.getCameraPosition().target;
                getUsersCallForLocation(center.latitude, center.longitude);
                // Zavoláme našu novú optimalizovanú metódu namiesto priameho načítavania!

                listenToFirestoreUsers();

            }
        });

        GPSTracker track = new GPSTracker(this);

        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            // 2D mapa
            /*CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);*/

            // Okamžitý presun a naklonenie do 3D bez animácie pri štarte mapy
            com.google.android.gms.maps.model.CameraPosition cameraPosition =
                    new com.google.android.gms.maps.model.CameraPosition.Builder()
                            .target(new LatLng(latitude, longitude))
                            .zoom(zoomSize)
                            .tilt(45f) // 3D náklon
                            .build();
            mMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));


            if (latitude != 0.0 && longitude != 0.0) {
                if (rl_Loader != null) {
                    rl_Loader.setVisibility(View.GONE);
                }
            } else {
                if (rl_Loader != null) {
                    rl_Loader.setVisibility(View.GONE);
                }
            }

            startLocationUpdates();
            //locationUpdate();

        } else {
            Toast.makeText(this, "Vaše GPS/Určovanie polohy je vypnuté ➡️ zapnite ho!", Toast.LENGTH_LONG).show();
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

        // 🛠️ ZAPNEME ODPOSLUCH IHNEĎ PO NAČÍTANÍ MAPY PRI ŠTARTE APP [1]

        listenToFirestoreUsers();


    }


    private void getUsersCallForLocation(double centerLat, double centerLng) {
        FirestoreHelper.getUsersList(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> resultList) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
                if (mMap == null) return;

                // 🛠️ JEDINÁ KOMBINOVANÁ POISTKA: Odfiltrujeme vlastný profil, offline a neaktívnych [1]
                List<UsersResult> activeUsers = new ArrayList<>();
                long currentTime = System.currentTimeMillis();

                for (UsersResult user : resultList) {
                    if (user.getUserId().equalsIgnoreCase(user_id)) continue;
                    if (user.getLat() == null || user.getLng() == null) continue;

                    long userLastActive = user.getLastActive();

                    // Ak je užívateľ offline v DB, ALEBO ak neodpovedal viac ako 2 minúty [1]
                    if (!user.isOnline() || (userLastActive > 0 && (currentTime - userLastActive) > 120000)) {
                        continue; // Ignorujeme ho úplne
                    }
                    activeUsers.add(user);
                }

                List<UsersResult> nearbyList = new ArrayList<>();
                List<UsersResult> interestMatchList = new ArrayList<>();

                float mapViewportRadiusKm = 50.0f;
                try {
                    VisibleRegion visibleRegion = mMap.getProjection().getVisibleRegion();
                    float[] distanceResults = new float[1];
                    Location.distanceBetween(
                            visibleRegion.farLeft.latitude, visibleRegion.farLeft.longitude,
                            visibleRegion.nearRight.latitude, visibleRegion.nearRight.longitude,
                            distanceResults
                    );
                    mapViewportRadiusKm = (distanceResults[0] / 2) / 1000f;
                } catch (Exception e) {
                    Log.e("HomeActivity", "Chyba pri získavaní výrezu", e);
                }

                // Teraz prechádzame už len čistých AKTÍVNYCH užívateľov
                for (UsersResult user : activeUsers) {
                    try {
                        double userLat = Double.parseDouble(user.getLat());
                        double userLng = Double.parseDouble(user.getLng());

                        float[] results = new float[1];
                        Location.distanceBetween(centerLat, centerLng, userLat, userLng, results);
                        float distanceInM = results[0];
                        float distanceInKm = results[0] / 1000f;

                        // 1. Poloha (< 30 m pre test na stole)
                        if (distanceInM <= 30) {
                            nearbyList.add(user);
                        } else {
                            shownProximityPopups.remove(user.getUserId());
                        }

                        // 2. Záujmy (Zásadná 50% zhoda)
                        if (distanceInKm <= mapViewportRadiusKm) {
                            List<String> otherInterests = user.getInterests();
                            int matchPercent = 0;
                            if (myInterests != null && !myInterests.isEmpty() && otherInterests != null && !otherInterests.isEmpty()) {
                                matchPercent = calculateMatchPercentage(myInterests, otherInterests);
                            }

                            if (matchPercent >= 50) {
                                interestMatchList.add(user);
                            }
                        } else {
                            shownMatchPopups.remove(user.getUserId());
                        }

                    } catch (NumberFormatException e) {
                        Log.e("HomeActivity", "Chyba pri prevode", e);
                    }
                }

                updateMarkersOnMap(activeUsers);

                // SPRACOVANIE: Blízka poloha
                if (nearbyList.size() > 2) {
                    showBulkMatchDialog(nearbyList, "MULTIPLE USERS NEARBY!", "There are several matching profiles close to you.");
                } else if (nearbyList.size() == 1) {
                    UsersResult target = nearbyList.get(0);
                    if (!shownProximityPopups.contains(target.getUserId())) {
                        shownProximityPopups.add(target.getUserId());
                        showProximityMatchDialog(target);

                        if (user_id.compareTo(target.getUserId()) < 0) {
                            saveMatchToHistory(target, "proximity");
                        }
                    }
                }

                // SPRACOVANIE: Záujmy (Interests)
                if (interestMatchList.size() > 1) {
                    showBulkMatchDialog(interestMatchList, "COMMON INTERESTS MATCH!", "You share common interests with these people.");
                } else if (interestMatchList.size() == 1) {
                    UsersResult target = interestMatchList.get(0);
                    if (!shownMatchPopups.contains(target.getUserId())) {
                        shownMatchPopups.add(target.getUserId());
                        showInterestMatchDialog(target);

                        if (user_id.compareTo(target.getUserId()) < 0) {
                            saveMatchToHistory(target, "interest");
                        }
                    }
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                if (rl_Loader != null) rl_Loader.setVisibility(View.GONE);
            }
        });
    }



    private void drawMyOwnMarker() {
        if (latitude != null && longitude != null) {

            // KĽÚČOVÝ FIX: Ak tvoj vlastný marker už existuje, iba ho posunieme.

            // Žiadne vymazávanie, žiadne volanie Glide, žiadne blikanie!

            if (myMarker != null) {

                myMarker.setPosition(new LatLng(latitude, longitude));

                return; // Ukončíme metódu skôr, zvyšok s Glide sa nespustí

            }


            try {
                final JSONObject myData = new JSONObject();
                myData.put("name", user_name);
                myData.put("age", user_age);
                myData.put("distance", "0m");
                myData.put("user_image", user_image != null ? user_image : "");
                myData.put("user_id", user_id);

                // Načítame mesto, ktoré používateľ zadal manuálne vo svojom profile (predvolene prázdne)
                String myCity = getData(HomeActivity.this, "user_city", "");

                Glide.with(HomeActivity.this)
                        .asBitmap()
                        .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {

                                String style = "edge";

                                Bitmap finalMarker;

                                if (style.equalsIgnoreCase("edge")) {

                                    //finalMarker = getSquareMarkerBitmap(resource, user_username, user_age, myCity);
                                    //finalMarker = getSquareMarkerBitmap(resource, user_username, user_age, user_city);
                                    finalMarker = getSquareMarkerBitmap(resource, user_username, user_age, myCity, "");


                                } else {
                                    finalMarker = createStoreMarkerWithBitmap(resource, user_username, user_age);
                                }

                                if (myMarker != null) {
                                    myMarker.remove(); // Odstráni starý marker pred vykreslením nového
                                }

                                myMarker = mMap.addMarker(new MarkerOptions()
                                        .position(new LatLng(latitude, longitude))
                                        .snippet(myData.toString())
                                        .title("Ja")
                                        .icon(BitmapDescriptorFactory.fromBitmap(finalMarker)));
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {
                            }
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

        // 1. Zmenené na GONE, aby sa loader nikdy neukázal [2]

        if (rl_Loader != null) {

            rl_Loader.setVisibility(View.GONE);

        }


        FirestoreHelper.getUsersList(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {

            @Override

            public void onSuccess(List<UsersResult> resultList) {

                if (rl_Loader != null) {

                    rl_Loader.setVisibility(View.GONE);

                }

                list = resultList;


                if (mMap != null) {

                    clearMap();

                    activeMarkers.clear(); // ⬅️ PRIDAJ TENTO RIADOK sem


                    if (latitude != null && longitude != null) {

                        try {

                            final JSONObject myData = new JSONObject();

                            myData.put("name", user_name);

                            myData.put("age", user_age);

                            myData.put("distance", String.format("GPS: %.4f, %.4f", latitude, longitude));

                            myData.put("user_id", user_id);


                            Glide.with(HomeActivity.this)

                                    .asBitmap()

                                    .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)

                                    .into(new CustomTarget<Bitmap>() {

                                        @Override

                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {

                                            //String style = getData(HomeActivity.this, "marker_style", "edge");
                                            String style = "edge";

                                            Bitmap finalMarker;


                                            // 2. ČISTÉ NAČÍTANIE MESTA BEZ GEOCODERA, KTORÝ TO ZAMRAZOVAL [1]

                                            String myCity = getData(HomeActivity.this, "user_city", "");


                                            if (style.equalsIgnoreCase("edge")) {

                                                finalMarker = getSquareMarkerBitmap(resource, user_username, user_age, myCity, "");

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

                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                        }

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

        //String style = getData(HomeActivity.this, "marker_style", "edge");
        String style = "edge";

        String usernameVal = "";
        String ageVal = "";
        String stateVal = "";

        try {
            if (data != null && !data.isEmpty()) {
                JSONObject obj = new JSONObject(data);
                usernameVal = obj.optString("username", name);
                ageVal = obj.optString("age", "");
                stateVal = obj.optString("city", "Locating...");
            }
        } catch (Exception ignored) {
        }

        // 1. NASTAVENIE PREDVOLENÉHO LOGA (PLACEHOLDER) PODĽA ŠTÝLU
        Bitmap placeholderBitmap = null;
        Bitmap defaultLogo = android.graphics.BitmapFactory.decodeResource(getResources(), R.drawable.logo_1);

        if (style.equalsIgnoreCase("edge")) {
            placeholderBitmap = getSquareMarkerBitmap(defaultLogo, usernameVal, ageVal, stateVal, distance);
        } else {
            placeholderBitmap = getCircularBitmap(defaultLogo); // Obnovený kruhový placeholder
        }

        if (placeholderBitmap == null) {
            placeholderBitmap = getSquareMarkerBitmap(defaultLogo, usernameVal, ageVal, stateVal, distance);
        }

        final Marker marker = mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .snippet(data)
                .title(name)
                .icon(BitmapDescriptorFactory.fromBitmap(placeholderBitmap)));
        activeMarkers.add(marker);

        // 2. DYNAMICKÉ NAČÍTANIE SKUTOČNEJ FOTKY POUŽÍVATEĽA CEZ GLIDE
        if (image != null && !image.isEmpty()) {
            final String finalUsername = usernameVal;
            final String finalAge = ageVal;
            final String finalState = stateVal;

            Glide.with(HomeActivity.this)
                    .asBitmap()
                    .load(image)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            if (marker != null) {
                                Bitmap finalBitmap = null;

                                if (style.equalsIgnoreCase("edge")) {
                                    // Hranatý štýl s fotkou a kompletnými textami
                                    finalBitmap = getSquareMarkerBitmap(resource, finalUsername, finalAge, finalState, distance);
                                } else {
                                    // Kruhový štýl (vrátená pôvodná funkčnosť)
                                    finalBitmap = getCircularBitmap(resource);
                                }

                                if (finalBitmap != null) {
                                    try {
                                        marker.setIcon(BitmapDescriptorFactory.fromBitmap(finalBitmap));
                                    } catch (IllegalArgumentException e) {
                                        android.util.Log.w("MEETMEE_DEBUG", "Ignorujem Unmanaged descriptor pád.");
                                    }
                                }
                            }
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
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
        float density = getResources().getDisplayMetrics().density;
        int targetSize = (int) (60 * density); // Dynamické prispôsobenie na 60dp (rovnaká veľkosť ako Edge fotka!)

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int size = Math.min(width, height);
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        Bitmap squareBitmap = Bitmap.createBitmap(bitmap, x, y, size, size);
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
        if (myInterests == null || otherInterests == null || myInterests.isEmpty() || otherInterests.isEmpty()) {
            return 0;
        }

        int sharedCount = 0;
        for (String interest : myInterests) {
            if (otherInterests.contains(interest)) {
                sharedCount++;
            }
        }

        // Kľúčový fix: Delíme veľkosťou väčšieho zoznamu namiesto jednostranného
        int maxSize = Math.max(myInterests.size(), otherInterests.size());
        return (sharedCount * 100) / maxSize;
    }


    private void loadMap() {
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            // POISTKA: Ak súradnice po prebudení ešte nie sú zamerané, nevoláme Firestore, ale MAPU NECHÁME TAK (nemažeme ju!)
            if (latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0) {
                getUsersCallForLocation(latitude, longitude);
            } else {
                android.util.Log.w("HomeActivity", "GPSTracker vrátil 0.0, čakám na platné zameranie polohy. Mapu nemažeme!");
            }
        } else {
            track.showSettingsAlert();
        }
    }


    private void getProfileCall(final View v) {
        if (user_id == null || user_id.isEmpty()) return;
        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {

                // Vyčistíme lokálne poistky pri načítaní nového profilu (vyrieši zmenu v nastaveniach!)
                shownMatchPopups.clear();



                try {
                    user_image = object.optString("user_image", "");
                    user_name = object.optString("name", "");
                    user_age = object.optString("age", "");
                    user_username = object.optString("username", "");
                    user_city = object.optString("city", "");

                    // 🛠️ FALLBACK NA POSLEDNÚ PRESNÚ POLOHU: Ak GPS ešte nezameralo, načítame starú polohu z profilu! [1]

                    if ((latitude == null || longitude == null || latitude == 0.0) && object.has("lat") && object.has("lng")) {

                        latitude = Double.parseDouble(object.optString("lat", "0.0"));

                        longitude = Double.parseDouble(object.optString("lng", "0.0"));

                    }


                    // VYČISTENIE A BEZPEČNÉ SAMOSTATNÉ PARSOVANIE ZÁUJMOV [1]

                    myInterests.clear();

                    if (object.has("interests") && !object.isNull("interests")) {

                        try {

                            JSONArray arr = object.getJSONArray("interests");

                            for (int i = 0; i < arr.length(); i++) {

                                myInterests.add(arr.getString(i));

                            }

                        } catch (JSONException je) {

                            // Ak sa záujmy nepodarí načítať, zalogujeme to, ale nespôsobíme pád mapy! [1]

                            android.util.Log.e("MEETMEE_DEBUG", "Chyba parsovania záujmov: " + je.getMessage());

                        }

                    }


                    Glide.with(getApplicationContext()) // ⬅️ Bezpečný kontext celej aplikácie, ktorý nikdy nespôsobí pád!
                            .load(user_image)
                            .placeholder(R.drawable.logo_1)
                            .into(profile_image);


                    drawMyOwnMarker();

                    if (mMap != null) {

                        loadMap();

                    }

                    // 🛠️ PRIDAJ TENTO JEDEN RIADOK SEM NA KONIEC onSuccess():

                    startLocationUpdates(); // Spustí GPS aktualizácie až po kompletnom načítaní nových záujmov!


                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // V HomeActivity.java prepíš prázdne onFailure v getProfileCall:

// V HomeActivity.java v getProfileCall prepíš prázdne onFailure:

            @Override

            public void onFailure(String errorMessage) {

                if (rl_Loader != null) {

                    rl_Loader.setVisibility(View.GONE);

                }

                // Zobrazí ti presnú príčinu zlyhania na displeji!

                Toast.makeText(HomeActivity.this, "Zlyhanie Home profilu: " + errorMessage, Toast.LENGTH_LONG).show();

            }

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

        // 🛠️ OPRAVENÝ GLIDE PRE DIALÓG ZHODY (Zobrazí správne partnerovu fotku):

        try {

            Glide.with(getApplicationContext()) // Bezpečný kontext celej aplikácie! [1]

                    .load(object.getString("user_image")) // Načíta fotku partnera z JSONu!

                    .placeholder(R.drawable.logo_1)

                    .into(img_user); // Vloží do ImageView dialógu!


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

        // POISTKA: Voláme metódu iba ak súradnice nie sú null (bráni pádu aplikácie) [2]
        if (latitude != null && longitude != null) {
            callUpdateLocation(latitude, longitude);
        }
    }


    private void mapZoom(Boolean status) {
        zoomCount = Integer.parseInt(txt_zCount.getText().toString().replace(" %", ""));
        if (status) {
            if (zoomCount < 100) {
                zoomCount = zoomCount + 5;
                zoomSize = zoomSize + 0.85f;
                txt_zCount.setText("" + zoomCount);
                /*CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
                mMap.animateCamera(location);   -- 2D mapa */

                // 3D pozícia s predvoleným náklonom 45 stupňov
                com.google.android.gms.maps.model.CameraPosition cameraPosition =

                        new com.google.android.gms.maps.model.CameraPosition.Builder()

                                .target(new LatLng(latitude, longitude))

                                .zoom(zoomSize)

                                .tilt(45f) // 3D efekt!

                                .build();

                mMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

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

    private Bitmap getSquareMarkerBitmap(Bitmap bitmap, String username, String age, String subText, String distance) {
        float density = getResources().getDisplayMetrics().density;
        int w = (int) (60 * density);
        int markerBodyHeight = (int) (80 * density); // Výška obdĺžnikového tela (80dp)
        int triangleHeight = (int) (8 * density); // Výška červeného trojuholníka (8dp)
        int h = markerBodyHeight + triangleHeight; // Celková výška bitmapy (88dp)

        Bitmap output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setAntiAlias(true);

        // 1. Biele pozadie tela okienka (iba obdĺžnik)
        paint.setColor(0xFFFFFFFF);
        paint.setStyle(android.graphics.Paint.Style.FILL);
        canvas.drawRect(0, 0, w, markerBodyHeight, paint);

        // 2. Fotka na horných 3/4 obdĺžnika (0 až 60dp)
        int photoHeight = (int) (markerBodyHeight * 0.75f); // 60dp
        if (bitmap != null) {
            int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
            Bitmap squarePhoto = Bitmap.createBitmap(bitmap, (bitmap.getWidth() - size) / 2, (bitmap.getHeight() - size) / 2, size, size);
            Bitmap scaledPhoto = Bitmap.createScaledBitmap(squarePhoto, w, photoHeight, true);
            canvas.drawBitmap(scaledPhoto, 0, 0, paint);
        }

        // 3. Jemné ohraničenie tela obdĺžnika
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setColor(0xFFDDDDDD);
        paint.setStrokeWidth(2 * density);
        canvas.drawRect(0, 0, w, markerBodyHeight, paint);

        // 4. TEXTY na spodnej 1/4 obdĺžnika (60dp až 80dp)
        paint.setStyle(android.graphics.Paint.Style.FILL);

        // Riadok 1: "username (vek)"
        paint.setFakeBoldText(true);
        paint.setTextSize(6.5f * density);
        paint.setColor(0xFF222222);
        String displayUser = (username != null && !username.isEmpty()) ? username : "User";
        String ageText = (age != null && !age.isEmpty()) ? " (" + age + ")" : "";
        canvas.drawText(displayUser + ageText, 4 * density, photoHeight + 7 * density, paint);

        // Riadok 2: "City / Mesto"
        paint.setFakeBoldText(false);
        paint.setColor(0xFF666666);
        paint.setTextSize(5.5f * density);
        String cityText = (subText != null && !subText.isEmpty() && !subText.equalsIgnoreCase("Locating...")) ? subText : "Unknown";
        canvas.drawText(cityText, 4 * density, photoHeight + 13 * density, paint);

        // Riadok 3: "Vzdialenosť"
        String distText = (distance != null && !distance.isEmpty()) ? distance : "";
        canvas.drawText(distText, 4 * density, photoHeight + 19 * density, paint);

        // 5. 🛠️ VYKRESLENIE ČERVENÉHO TROJUHOLNÍKA NA SPODKU [1]
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo((w / 2f) - (6 * density), markerBodyHeight); // Ľavý horný bod trojuholníka
        path.lineTo((w / 2f) + (6 * density), markerBodyHeight); // Pravý horný bod trojuholníka
        path.lineTo(w / 2f, h); // Spodný hrot (ukazuje presne na GPS súradnicu!)
        path.close();

        paint.setColor(0xFFFF0000); // Červená farba trojuholníka [1]
        paint.setStyle(android.graphics.Paint.Style.FILL);
        canvas.drawPath(path, paint);

        return output;
    }


    // SÚBOR: HomeActivity.java (NAHRAĎ TIE DVE PÔVODNÉ METÓDY TÝMTO BLOKOM)

    private void showInterestMatchDialog(UsersResult user) {
    //    private void showInterestMatchDialog(UsersResult user) {

        // RAM poistku kontrolujeme IBA vtedy, ak ide o lokálnu detekciu


        /*if (!isFromDatabase) {

            //if (shownMatchPopups.contains(user.getUserId())) return;

            //shownMatchPopups.add(user.getUserId());

        }*/


        if (shownMatchPopups.contains(user.getUserId())) return;
        shownMatchPopups.add(user.getUserId());

        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        View parentView = getLayoutInflater().inflate(R.layout.activity_match_profile, null);
        dialog.setContentView(parentView);
        dialog.setCancelable(false);

        ImageView match_partner_image = dialog.findViewById(R.id.match_partner_image);
        ImageView user_profile_image1 = dialog.findViewById(R.id.user_profile_image1);
        TextView tv_congratulation = dialog.findViewById(R.id.tv_congratulation);
        TextView details_tv2 = dialog.findViewById(R.id.details_tv2);
        Button skipTv = dialog.findViewById(R.id.skip_tv);

        // Spoločné záujmy
        List<String> common = new ArrayList<>();
        if (myInterests != null && user.getInterests() != null) {
            for (String interest : myInterests) {
                if (user.getInterests().contains(interest)) common.add(interest);
            }
        }
        String commonText = "Common interests: " + android.text.TextUtils.join(", ", common);

        tv_congratulation.setText("100% MATCH!");
        details_tv2.setText(commonText); // Vypíše spoločné záujmy!

        if (skipTv != null) {
            skipTv.setText("OK - Exit");
            skipTv.setOnClickListener(v -> dialog.dismiss());
        }

        Glide.with(HomeActivity.this).load(user_image).circleCrop().into(user_profile_image1);
        Glide.with(HomeActivity.this).load(user.getUserImage()).circleCrop().into(match_partner_image);

        View layMain = parentView.findViewById(R.id.lay_main);
        View dialogLoader = parentView.findViewById(R.id.rl_Loader);
        if (layMain != null) layMain.setVisibility(View.VISIBLE);
        if (dialogLoader != null) dialogLoader.setVisibility(View.GONE);

        dialog.show();
    }



    // SÚBOR: HomeActivity.java (showProximityMatchDialog)
    // V HomeActivity.java prepíš celú metódu showProximityMatchDialog():
    private void showProximityMatchDialog(UsersResult user) {

        // RAM poistku kontrolujeme IBA vtedy, ak ide    o lokálnu detekciu


        /*if (!isFromDatabase) {

            //if (shownProximityPopups.contains(user.getUserId())) return;

            //shownProximityPopups.add(user.getUserId());

        }*/


        if (shownProximityPopups.contains(user.getUserId())) return;
        shownProximityPopups.add(user.getUserId());

        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        View parentView = getLayoutInflater().inflate(R.layout.activity_match_profile, null);
        dialog.setContentView(parentView);
        dialog.setCancelable(false);

        ImageView match_partner_image = dialog.findViewById(R.id.match_partner_image);
        ImageView user_profile_image1 = dialog.findViewById(R.id.user_profile_image1);
        TextView tv_congratulation = dialog.findViewById(R.id.tv_congratulation);
        TextView details_tv2 = dialog.findViewById(R.id.details_tv2);
        Button skipTv = dialog.findViewById(R.id.skip_tv);

        // Výpočet vzdialenosti (Zo živého GeoPointu)
        String distStr = "";
        if (user.getLat() != null && user.getLng() != null && !user.getLat().isEmpty() && !user.getLng().isEmpty()
                && latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0) {
            try {
                float[] results = new float[1];
                Location.distanceBetween(latitude, longitude, Double.parseDouble(user.getLat()), Double.parseDouble(user.getLng()), results);
                float dist = results[0];
                distStr = dist < 1000 ? String.format(Locale.US, "%.0f m", dist) : String.format(Locale.US, "%.1f km", dist / 1000f);
            } catch (Exception ignored) {}
        }

        tv_congratulation.setText("USER NEARBY!");
        details_tv2.setText(!distStr.isEmpty() ? "Distance: " + distStr + "\nCongratulations! You are near." : "Congratulations! You are near.");

        if (skipTv != null) {
            skipTv.setText("OK - Exit");
            skipTv.setOnClickListener(v -> dialog.dismiss());
        }

        Glide.with(HomeActivity.this).load(user_image).circleCrop().into(user_profile_image1);
        Glide.with(HomeActivity.this).load(user.getUserImage()).circleCrop().into(match_partner_image);

        View layMain = parentView.findViewById(R.id.lay_main);
        View dialogLoader = parentView.findViewById(R.id.rl_Loader);
        if (layMain != null) layMain.setVisibility(View.VISIBLE);
        if (dialogLoader != null) dialogLoader.setVisibility(View.GONE);

        dialog.show();
    }




    private void showIncomingChatRequestDialog(UsersResult sender) {

        Dialog dialog = new Dialog(HomeActivity.this);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        dialog.setCancelable(true);

        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        dialog.setCanceledOnTouchOutside(true);


        View parentView = getLayoutInflater().inflate(R.layout.activity_match_profile, null);

        dialog.setContentView(parentView);


        ImageView match_partner_image = dialog.findViewById(R.id.match_partner_image);

        ImageView user_profile_image1 = dialog.findViewById(R.id.user_profile_image1);

        TextView tv_congratulation = dialog.findViewById(R.id.tv_congratulation);

        TextView details_tv2 = dialog.findViewById(R.id.details_tv2);


        TextView btnViewProfile = dialog.findViewById(R.id.btn_view_profile);

        Button sendMessageBtn = dialog.findViewById(R.id.Send_message_btn);

        Button skipTv = dialog.findViewById(R.id.skip_tv);


        tv_congratulation.setText("INCOMING CHAT REQUEST!");

        details_tv2.setText("User " + sender.getName() + " wants to chat with you!");


        // Pre prichádzajúci čet skryjeme nepotrebný popis profilu

        if (btnViewProfile != null) {

            btnViewProfile.setVisibility(View.GONE);

        }


        if (sendMessageBtn != null) {

            sendMessageBtn.setText("Accept Chat / Prijať");

            sendMessageBtn.setClickable(true);

            sendMessageBtn.setOnClickListener(v -> {

                Intent intent = new Intent(HomeActivity.this, ChatActivity.class);

                intent.putExtra("receiver_id", sender.getUserId());

                intent.putExtra("name", sender.getName());

                startActivity(intent);

                dialog.dismiss();

            });

        }


        // Tlačidlo Odmietnuť (spodný Button)

        if (skipTv != null) {

            skipTv.setText("Dismiss");

            skipTv.setOnClickListener(v -> dialog.dismiss());

        }


        Glide.with(HomeActivity.this)

                .load(user_image != null && !user_image.isEmpty() ? user_image : R.drawable.logo_1)

                .circleCrop()

                .into(user_profile_image1);


        Glide.with(HomeActivity.this)

                .load(sender.getUserImage() != null && !sender.getUserImage().isEmpty() ? sender.getUserImage() : R.drawable.logo_1)

                .circleCrop()

                .into(match_partner_image);


        // V HomeActivity.java v metóde showIncomingChatRequestDialog() pred dialog.show():

        // Prepojíme vnútro kontajnerov dialógu
        View layMain = parentView.findViewById(R.id.lay_main);
        View dialogLoader = parentView.findViewById(R.id.rl_Loader);

        // KĽÚČOVÝ FIX: Zobrazíme obsah žiadosti a natvrdo skryjeme čierny loader! [1]
        if (layMain != null) {
            layMain.setVisibility(View.VISIBLE);
        }
        if (dialogLoader != null) {
            dialogLoader.setVisibility(View.GONE);
        }


        // Nastaví šírku na 85% a výšku na 70% displeja [1, 2]

        dialog.getWindow().setLayout(

                (int) (getResources().getDisplayMetrics().widthPixels * 0.85),

                (int) (getResources().getDisplayMetrics().heightPixels * 0.70)

        );

        dialog.show();
    }


    // SÚBOR: HomeActivity.java (vložte pred úplne poslednú zátvorku })

    private void callUpdateLocation(double latitude, double longitude) {

        if (user_id == null || user_id.isEmpty()) return;


        // Bezpečný zápis presnej polohy do private/location podkolekcie

        FirestoreHelper.updatePrivateLocation(user_id, latitude, longitude, new FirestoreHelper.FirestoreCallback<Void>() {

            @Override

            public void onSuccess(Void result) {

                Log.d("MeetMee", "Presná poloha bola bezpečne uložená do privátnej zóny.");

            }


            @Override

            public void onFailure(String errorMessage) {

                Log.e("MeetMee", "Chyba pri ukladaní polohy: " + errorMessage);

            }

        });

    }


    // SÚBOR: HomeActivity.java (Zápis do Firestore)
// SÚBOR: HomeActivity.java (NAHRAĎ TÚTO METÓDU NA SPODKU SÚBORU):

    private void saveMatchToHistory(UsersResult user, String matchType) {

        if (user_id == null || user.getUserId() == null) return;

        // Zápis vykonáme okamžite! Lokálne RAM poistky nás chránia pred duplicitami počas behu appky.

        //writeMatchToFirestore(user, matchType);


        // KĽÚČOVÁ POISTKA: Najprv overíme, či už tento match v DB existuje [2]

        FirebaseFirestore.getInstance().collection("matches")

                .whereEqualTo("user_id", user_id)

                .whereEqualTo("partner_id", user.getUserId())

                .get()

                .addOnCompleteListener(task -> {

                    if (task.isSuccessful() && task.getResult() != null) {

                        // Match v DB ešte nie je, môžeme ho bezpečne zapísať [2]
                        if (task.getResult().isEmpty()) {

                            // Match v DB ešte nie je, zapíšeme nový

                            writeMatchToFirestore(user, matchType);

                        } else {

                            // KĽÚČOVÝ FIX: Ak match už existuje, aktualizujeme mu čas na najnovší!

                            for (com.google.firebase.firestore.DocumentSnapshot doc : task.getResult().getDocuments()) {

                                doc.getReference().update("timestamp", System.currentTimeMillis());

                            }

                        }

                        //writeMatchToFirestore(user, matchType);

                    } else {

                        Log.d("MEETMEE_DEBUG", "Zápis zrušený - Match už v histórii existuje.");

                    }

                });

    }

// Pridaj do HomeActivity.java pre zápis aktivity každých 30s:

    private void startHeartbeat() {

        if (heartbeatHandler == null) {

            heartbeatHandler = new Handler();

        }


        heartbeatRunnable = new Runnable() {

            @Override

            public void run() {

                if (user_id != null && !user_id.isEmpty()) {

                    // Zapíšeme aktuálny čas aktivity do Firestore [1]

                    FirebaseFirestore.getInstance().collection("users").document(user_id)

                            .update("last_active", System.currentTimeMillis());

                    Log.d("MEETMEE_DEBUG", "Heartbeat aktivity úspešne odoslaný...");

                }

                // Znova sa naplánuje o 30 sekúnd [1]

                heartbeatHandler.postDelayed(this, 30000);

            }

        };


        // Okamžite spustíme prvé odoslanie [1]

        heartbeatHandler.post(heartbeatRunnable);

    }


    private void stopHeartbeat() {

        // Odstránením callbacku bezpečne a úplne zastavíme celý cyklus na pozadí [1]

        if (heartbeatHandler != null && heartbeatRunnable != null) {

            heartbeatHandler.removeCallbacks(heartbeatRunnable);

        }

    }

    private void startChatListener() {
        isInitialChatLoad = true; // Reset pri každom prebudení
        chatListener = FirebaseFirestore.getInstance().collection("chats")
                .whereEqualTo("receiver_id", user_id)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    // IGNORUJEME STARÉ SPRÁVY PRI PRVOM SPOJENÍ
                    if (isInitialChatLoad) {
                        isInitialChatLoad = false;
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            com.google.firebase.firestore.DocumentSnapshot doc = dc.getDocument();
                            String senderId = doc.getString("sender_id");
                            if (senderId != null) {
                                fetchSenderAndShowDialog(senderId);
                            }
                        }
                    }
                });
    }


    private void fetchSenderAndShowDialog(String senderId) {
        // Načítame profil odosielateľa cez tvoj existujúci FirestoreHelper
        FirestoreHelper.getUserProfile(senderId, new FirestoreHelper.FirestoreCallback<org.json.JSONObject>() {
            @Override
            public void onSuccess(org.json.JSONObject object) {
                UsersResult sender = new UsersResult();
                sender.setUserId(senderId);
                sender.setName(object.optString("name", "Užívateľ"));
                sender.setUserImage(object.optString("user_image", ""));

                // Vyvolanie tvojho pripraveného dialógu prichádzajúceho četu
                showIncomingChatRequestDialog(sender);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("MeetMee", "Zlyhalo načítanie odosielateľa: " + errorMessage);
            }
        });
    }

    private void stopChatListener() {
        if (chatListener != null) {
            chatListener.remove();
            chatListener = null;
        }
    }

    private void startMatchesListener() {
        isInitialLoad = true; // Vždy resetujeme pri prebudení

        matchesListener = FirebaseFirestore.getInstance().collection("matches")
                .whereEqualTo("user_id", user_id)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots == null) return;

                    // POISTKA: Ignorujeme prvé načítanie starých matches z databázy
                    if (isInitialLoad) {
                        isInitialLoad = false;
                        return;
                    }

                    for (com.google.firebase.firestore.DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            com.google.firebase.firestore.DocumentSnapshot doc = dc.getDocument();

                            String partnerId = doc.getString("partner_id");
                            String matchType = doc.getString("match_type");

                            Toast.makeText(this, "Nový Match: " + matchType + " | Partner: " + partnerId, Toast.LENGTH_SHORT).show();

                            // ODKOMENTOVANÉ A OPRAVENÉ VOLANIE!
                            if (partnerId != null && matchType != null) {
                                fetchPartnerAndShowMatchDialog(partnerId, matchType);
                            }
                        }
                    }
                });
    }



    private void fetchPartnerAndShowMatchDialog(String partnerId, String matchType) {
        FirebaseFirestore.getInstance().collection("users").document(partnerId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        UsersResult partner = new UsersResult();
                        partner.setUserId(partnerId);
                        partner.setName(doc.getString("name"));
                        partner.setUserImage(doc.getString("user_image"));
                        partner.setCity(doc.getString("city"));

                        // NAČÍTANIE ŽIVÉHO GEOPOINTU (Vyrieši 724m chybu)
                        com.google.firebase.firestore.GeoPoint publicLoc = doc.getGeoPoint("public_location");
                        if (publicLoc != null) {
                            partner.setLat(String.valueOf(publicLoc.getLatitude()));
                            partner.setLng(String.valueOf(publicLoc.getLongitude()));
                        } else {
                            partner.setLat(String.valueOf(doc.get("lat")));
                            partner.setLng(String.valueOf(doc.get("lng")));
                        }

                        // BEZPEČNÉ NAČÍTANIE ZÁUJMOM
                        List<String> partnerInterests = (List<String>) doc.get("interests");
                        partner.setInterests(partnerInterests);

                        // 🛠️ KĽÚČOVÝ FIX: Vyčistíme lokálny zámok pre tohto partnera

                        shownProximityPopups.remove(partnerId);

                        shownMatchPopups.remove(partnerId);



                        // Spustenie správneho popupu s 1 parametrom!

                        if ("interest".equalsIgnoreCase(matchType)) {

                            showInterestMatchDialog(partner);

                        } else if ("proximity".equalsIgnoreCase(matchType)) {

                            showProximityMatchDialog(partner);

                        }


                        //showProximityMatchDialog(target, false);


                    }
                }).addOnFailureListener(e -> android.util.Log.e("HomeActivity", "Chyba: " + e.getMessage()));
    }



    private void stopMatchesListener() {
        if (matchesListener != null) {
            matchesListener.remove();
            matchesListener = null;
        }
    }

    private void sendInitChatMessage(UsersResult user) {
        Map<String, Object> chatData = new HashMap<>();
        chatData.put("sender_id", user_id); // Tvoje prihlásené ID [2]
        chatData.put("receiver_id", user.getUserId()); // ID partnera, s ktorým začínaš čet [2]
        chatData.put("chat_message", "Match Detected! Let's start chatting.");
        chatData.put("type", "text");
        chatData.put("timestamp", System.currentTimeMillis());

        // Zapíše úvodnú správu do Firestore kolekcie chats [2]
        FirebaseFirestore.getInstance().collection("chats").add(chatData);
    }

    private void clearMap() {

        if (mMap != null) {

            mMap.clear();

        }

        activeMarkers.clear(); // Vždy bezpečne vymaže aj zoznam pre Glide

    }

    private void writeMatchToFirestore(UsersResult user, String matchType) {
        if (matchType.equals("interest")) {
            limitHistorySize(user_id, () -> { // ⬅️ Obalíme zápis čistením
                Map<String, Object> data = new HashMap<>();
                data.put("user_id", user_id);
                data.put("partner_id", user.getUserId());
                data.put("timestamp", System.currentTimeMillis());
                data.put("match_type", "interest");
                FirebaseFirestore.getInstance().collection("matches").add(data);
            });

            // 2. NOVÝ ZÁPIS PRE PARTNERA (Partner ID -> Moje ID) - Spustí popup na druhom telefóne!

            limitHistorySize(user.getUserId(), () -> {

                Map<String, Object> data = new HashMap<>();

                data.put("user_id", user.getUserId());

                data.put("partner_id", user_id);

                data.put("timestamp", System.currentTimeMillis());

                data.put("match_type", "interest");

                FirebaseFirestore.getInstance().collection("matches").add(data);

            });


        } else if (matchType.equals("proximity")) {
            // Vyčistíme históriu pre mňa a zapíšeme
            limitHistorySize(user_id, () -> {
                Map<String, Object> myMatch = new HashMap<>();
                myMatch.put("user_id", user_id);
                myMatch.put("partner_id", user.getUserId());
                myMatch.put("timestamp", System.currentTimeMillis());
                myMatch.put("match_type", "proximity");
                FirebaseFirestore.getInstance().collection("matches").add(myMatch);
            });

            // Vyčistíme históriu pre partnera a zapíšeme
            limitHistorySize(user.getUserId(), () -> {
                Map<String, Object> partnerMatch = new HashMap<>();
                partnerMatch.put("user_id", user.getUserId());
                partnerMatch.put("partner_id", user_id);
                partnerMatch.put("timestamp", System.currentTimeMillis());
                partnerMatch.put("match_type", "proximity");
                FirebaseFirestore.getInstance().collection("matches").add(partnerMatch);
            });
        }
    }

    private void limitHistorySize(String uid, Runnable onComplete) {
        FirebaseFirestore.getInstance().collection("matches")
                .whereEqualTo("user_id", uid)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<com.google.firebase.firestore.DocumentSnapshot> docs = task.getResult().getDocuments();
                        // ZVÄČŠENÉ NA 20 PREPOJENÍ V HISTÓRII
                        if (docs.size() >= 20) {
                            int deleteCount = docs.size() - 19;
                            for (int i = 0; i < deleteCount; i++) {
                                docs.get(i).getReference().delete();
                            }
                        }
                    }
                    onComplete.run();
                });
    }


// 2. METÓDA: Spustenie odposluchu polohy s vysokou presnosťou pre všetky verzie Androidu

    private void startLocationUpdates() {

        // Klasický LocationRequest kompatibilný s každým API levelom

        LocationRequest req = LocationRequest.create()

                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)

                .setInterval(10000)

                .setFastestInterval(5000);


        try {

            fusedLocationClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());

        } catch (SecurityException ignored) {
        }

    }


// 1. METÓDA: Priamy zápis iba do public_location pre tvoj bleskový a presný test bez prepisovania z private!

    private void saveLocationToFirestore(double lat, double lng) {

        String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();

        if (myUid == null) return;


        GeoPoint geoPoint = new GeoPoint(lat, lng);

        Map<String, Object> data = new HashMap<>();

        data.put("public_location", geoPoint); // Ukladáme LEN do public_location, aby sme vyhrali nad Cloud funkciou!

        // 🛠️ JEDNODUCHÝ A SPRÁVNY ZÁPIS ČASU AKTIVITY [1]
        data.put("updated_at", com.google.firebase.Timestamp.now());


        // Používame .set() s merge pre bezpečný a bleskový zápis [4]
        db.collection("users").document(myUid)

                .set(data, SetOptions.merge())

                .addOnSuccessListener(aVoid -> android.util.Log.d("HomeActivity", "Presná poloha a čas úspešne zapísané!"))

                .addOnFailureListener(e -> android.util.Log.e("HomeActivity", "Chyba priameho zápisu polohy", e));

    }


    private void listenToMatches(String currentUserId) {
        db.collection("matches")
                // OPRAVA: Počúvame na všetky verzie názvov polí (user1/user2 aj user_id/partner_id)
                .where(com.google.firebase.firestore.Filter.or(
                        com.google.firebase.firestore.Filter.equalTo("user_id", currentUserId),
                        com.google.firebase.firestore.Filter.equalTo("partner_id", currentUserId),
                        com.google.firebase.firestore.Filter.equalTo("user1", currentUserId),
                        com.google.firebase.firestore.Filter.equalTo("user2", currentUserId)
                ))
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        String matchId = dc.getDocument().getId();
                        String status = dc.getDocument().getString("status");

                        if (dc.getType() == DocumentChange.Type.ADDED || dc.getType() == DocumentChange.Type.MODIFIED) {
                            if ("distance_matched".equals(status)) {
                                showDistanceMatchPopup(matchId);
                            } else if ("chat_active".equals(status)) {
                                if (activeDialog != null) activeDialog.dismiss();
                                startChatActivity(matchId);
                            }
                        } else if (dc.getType() == DocumentChange.Type.REMOVED) {
                            if (activeDialog != null) {
                                activeDialog.dismiss();
                                activeDialog = null;
                            }
                        }
                    }
                });
    }


    private void showDistanceMatchPopup(String matchId) {
        if (activeDialog != null) activeDialog.dismiss();

        View view = getLayoutInflater().inflate(R.layout.dialog_distance_match, null);
        ImageView imgProfile = view.findViewById(R.id.img_profile_icon);
        Button btnOkSave = view.findViewById(R.id.btn_ok_save);

        if (rl_Loader != null) {
            rl_Loader.setVisibility(View.GONE);
        }

        TextView detailsTv = view.findViewById(R.id.details_tv);

        if (detailsTv != null) {
            detailsTv.setText("Distance: Calculating...");
        } else {
            btnOkSave.setText("Distance: Calculating...");
        }

        activeDialog = new AlertDialog.Builder(this).setView(view).setCancelable(false).create();

        String otherUserId = matchId.replace(user_id, "").replace("_", "");
        final TextView finalDetailsTv = detailsTv;

        db.collection("users").document(otherUserId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                double partnerLat = 0.0;
                double partnerLng = 0.0;

                com.google.firebase.firestore.GeoPoint publicLoc = doc.getGeoPoint("public_location");
                if (publicLoc != null) {
                    partnerLat = publicLoc.getLatitude();
                    partnerLng = publicLoc.getLongitude();
                } else {
                    Object latObj = doc.get("lat");
                    Object lngObj = doc.get("lng");
                    if (latObj != null && lngObj != null) {
                        try {
                            partnerLat = Double.parseDouble(String.valueOf(latObj));
                            partnerLng = Double.parseDouble(String.valueOf(lngObj));
                        } catch (Exception ignored) {}
                    }
                }

                if (latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0 && partnerLat != 0.0 && partnerLng != 0.0) {
                    float[] results = new float[1];
                    Location.distanceBetween(latitude, longitude, partnerLat, partnerLng, results);
                    float dist = results[0];
                    String distStr = dist < 1000 ? String.format(Locale.US, "%.0f m", dist) : String.format(Locale.US, "%.1f km", dist / 1000f);

                    if (finalDetailsTv != null) {
                        finalDetailsTv.setText("Distance: " + distStr);
                        btnOkSave.setText("Save to History");
                    } else {
                        btnOkSave.setText("Distance: " + distStr + " - Save to History");
                    }
                } else {
                    String errorMsg = "Distance: Unknown";
                    if (latitude == null || longitude == null || (latitude == 0.0 && longitude == 0.0)) {
                        errorMsg = "Distance: My GPS Null";
                    } else if (partnerLat == 0.0 || partnerLng == 0.0) {
                        errorMsg = "Distance: Partner GPS Null";
                    }

                    if (finalDetailsTv != null) {
                        finalDetailsTv.setText(errorMsg);
                        btnOkSave.setText("Save to History");
                    } else {
                        btnOkSave.setText(errorMsg + " - Save to History");
                    }
                }
            }
        });

        imgProfile.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, imgProfile);
            popup.getMenu().add("Zobraz Profil");
            popup.getMenu().add("Start Chat");
            popup.setOnMenuItemClickListener(item -> {
                if ("Zobraz Profil".equals(item.getTitle())) {
                    Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                    intent.putExtra("OTHER_USER_ID", otherUserId);
                    startActivity(intent);
                } else {
                    db.collection("matches").document(matchId).update("status", "chat_active");
                }
                return true;
            });
            popup.show();
        });

        // 🛠️ OPRAVENÉ: Match sa z databázy nevymazáva [1]
        btnOkSave.setOnClickListener(v -> {
            if (activeDialog != null) {
                activeDialog.dismiss();
                activeDialog = null;
            }
        });

        activeDialog.show();
    }






    private void startChatActivity(String matchId) {
        startActivity(new Intent(this, ChatActivity.class).putExtra("MATCH_ID", matchId));
    }

    private Bitmap createCustomMarkerBitmap(String name, Integer age, String city) {
        View markerView = getLayoutInflater().inflate(R.layout.view_custom_marker, null);

        // 1. Nastavenie: Meno (Vek) do txt_name
        TextView txtName = markerView.findViewById(R.id.txt_name);
        if (txtName != null) {
            String formattedText = name + ((age != null && age > 0) ? " (" + age + ")" : "");
            txtName.setText(formattedText);
        }

        // 2. Nastavenie: Mesto do txt_distance (bude hneď pod menom)
        TextView txtDistance = markerView.findViewById(R.id.txt_distance);
        if (txtDistance != null) {
            txtDistance.setText(city != null ? city : "");
        }

        // Meranie a vykreslenie do Bitmapy bez kruhov
        markerView.measure(View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(150, View.MeasureSpec.EXACTLY));
        markerView.layout(0, 0, markerView.getMeasuredWidth(), markerView.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(markerView.getMeasuredWidth(), markerView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        markerView.draw(new Canvas(bitmap));

        return bitmap;
    }

    private void listenToFirestoreUsers() {
        if (db == null) return;
        if (usersListener != null) return; // Zabránime duplicite dopytov

        // 🛠️ REAL-TIME ODPOSLUCH ZMIEN: Mapa sa prekreslí sama pri každej zmene online stavu [1]
        usersListener = db.collection("users").addSnapshotListener((value, error) -> {
            if (error != null) {
                android.util.Log.e("HomeActivity", "Chyba real-time načítania: " + error.getMessage());
                return;
            }

            if (value == null) return;

            List<UsersResult> incomingUsers = parseUsersFromSnapshot(value);

            // Skontrolujeme, či sa zmenilo niečo dôležité (meno, fotka...)
            if (haveVisualsChanged(lastUsersList, incomingUsers)) {
                lastUsersList = incomingUsers;
                if (latitude != null && longitude != null) {
                    getUsersCallForLocation(latitude, longitude);
                }
            }
        });
    }


    // Prevedie dáta z Firestore snapshotu na čistý zoznam objektov UsersResult
    private List<UsersResult> parseUsersFromSnapshot(QuerySnapshot value) {
        List<UsersResult> userList = new ArrayList<>();
        if (value != null) {
            for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                try {
                    UsersResult user = doc.toObject(UsersResult.class);
                    if (user != null) {
                        // 1. ZÁLOHA PRE ID POUŽÍVATEĽA
                        if (user.getUserId() == null || user.getUserId().isEmpty()) {
                            user.setUserId(doc.getId());
                        }

                        // 2. RUČNÁ ZÁLOHA PRE FOTKU (ak ju toObject kvôli anotácii nenašiel)
                        if (user.getUserImage() == null || user.getUserImage().isEmpty()) {
                            String imgUrl = doc.getString("user_image");
                            if (imgUrl == null) {
                                imgUrl = doc.getString("userImage");
                            }
                            user.setUserImage(imgUrl);
                        }

                        // 3. RUČNÁ ZÁLOHA PRE SÚRADNICE
                        if (user.getLat() == null || user.getLat().isEmpty()) {
                            Object lat = doc.get("lat");
                            user.setLat(lat != null ? String.valueOf(lat) : "");
                        }
                        if (user.getLng() == null || user.getLng().isEmpty()) {
                            Object lng = doc.get("lng");
                            user.setLng(lng != null ? String.valueOf(lng) : "");
                        }

                        userList.add(user);
                    }
                } catch (Exception e) {
                    android.util.Log.e("HomeActivity", "Chyba parsovania: " + doc.getId(), e);
                }
            }
        }
        return userList;
    }




    // Skontroluje, či sa zmenilo ID, meno alebo fotka používateľov
    private boolean haveVisualsChanged(List<UsersResult> oldList, List<UsersResult> newList) {
        if (oldList == null || newList == null) return true;
        if (oldList.size() != newList.size()) return true;

        for (int i = 0; i < newList.size(); i++) {
            UsersResult oldUser = oldList.get(i);
            UsersResult newUser = newList.get(i);

            String oldId = oldUser.getUserId() != null ? oldUser.getUserId() : "";
            String newId = newUser.getUserId() != null ? newUser.getUserId() : "";
            String oldName = oldUser.getName() != null ? oldUser.getName() : "";
            String newName = newUser.getName() != null ? newUser.getName() : "";
            String oldImg = oldUser.getUserImage() != null ? oldUser.getUserImage() : "";
            String newImg = newUser.getUserImage() != null ? newUser.getUserImage() : "";

            // 🛠️ NAČÍTANIE STAVU ONLINE A ČASU AKTIVITY PRE POROVNANIE [1]
            boolean oldOnline = oldUser.isOnline();
            boolean newOnline = newUser.isOnline();
            long oldActive = oldUser.getLastActive();
            long newActive = newUser.getLastActive();

            // Ak sa zmenilo ID, meno, fotka, stav online ALEBO čas aktivity, vrátime true [1]
            if (!oldId.equals(newId) ||
                    !oldName.equals(newName) ||
                    !oldImg.equals(newImg) ||
                    oldOnline != newOnline ||
                    oldActive != newActive) {
                return true;
            }
        }
        return false;
    }


    private void updateMarkersOnMap(List<UsersResult> newList) {
        if (mMap == null) return;

        java.util.Set<String> newIds = new java.util.HashSet<>();

        for (UsersResult user : newList) {
            if (user.getUserId().equalsIgnoreCase(user_id)) continue;
            if (user.getLat() == null || user.getLng() == null) continue;

            newIds.add(user.getUserId());
            LatLng position = new LatLng(Double.parseDouble(user.getLat()), Double.parseDouble(user.getLng()));

            if (activeMarkersMap.containsKey(user.getUserId())) {
                // Používateľ už na mape je -> iba aktualizujeme polohu! Žiadne mazanie ani blikanie fotky!
                Marker marker = activeMarkersMap.get(user.getUserId());
                if (marker != null) {
                    marker.setPosition(position);
                }
            } else {
                // Nový používateľ -> vytvoríme nový marker a uložíme ho do mapy
                Marker marker = addCustomMarker(position.latitude, position.longitude, user.getUserImage(), user.getName(), user.getDistance() + " km", new Gson().toJson(user));
                activeMarkersMap.put(user.getUserId(), marker);
            }
        }

        // Odstránime z mapy ľudí, ktorí už v novom zozname nie sú
        java.util.Iterator<Map.Entry<String, Marker>> it = activeMarkersMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Marker> entry = it.next();
            if (!newIds.contains(entry.getKey())) {
                entry.getValue().remove(); // Zmaže marker z Google Mapy
                it.remove(); // Zmaže marker z našej pamäte
            }
        }
    }

    private void showBulkMatchDialog(List<UsersResult> matchedUsers, String title, String description) {

        Dialog dialog = new Dialog(HomeActivity.this);
        if (dialog.getWindow() != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            dialog.getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        View parentView = getLayoutInflater().inflate(R.layout.dialog_bulk_nearby, null);
        dialog.setContentView(parentView);
        dialog.setCancelable(false);

        // Teraz už ID txt_nearby_title v XML bezpečne existuje!
        TextView tvTitle = parentView.findViewById(R.id.txt_nearby_title);
        RecyclerView rvBulk = parentView.findViewById(R.id.rv_nearby_users);
        Button btnClose = parentView.findViewById(R.id.btn_close_bulk);

        if (tvTitle != null) {
            tvTitle.setText(title);
        }

        if (rvBulk != null) {
            rvBulk.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false));
            NearbyAdapter adapter = new NearbyAdapter(matchedUsers, user -> {
                Intent intent = new Intent(HomeActivity.this, ViewProfileActivity.class);
                intent.putExtra("user_id", user.getUserId());
                startActivity(intent);
                dialog.dismiss();
            });
            rvBulk.setAdapter(adapter);
        }

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.getWindow().setLayout(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.90),
                (int) (getResources().getDisplayMetrics().heightPixels * 0.50)
        );
        dialog.show();

        speakText("Attention! Multiple nearby matches detected close to you!");

        //  txttospeech   speakText

    }

    private void speakText(String text) {

        // 🛠️ KĽÚČOVÝ FIX: Spustíme inicializáciu na hlavnom vlákne (UI Thread) [1.1]

        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {

            if (tts != null) {

                tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

            } else {

                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {

                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {

                        tts.setLanguage(Locale.US);

                        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

                    }

                });

            }

        });

    }

    private void stopUpdates() {
        if (chatListener != null) {
            chatListener.remove();
            chatListener = null;
        }
    }

    @Override
    protected void onDestroy() {
        stopUpdates();

        // 🛠️ OPRAVA: Bezpečné vypnutie hlasového motora pri zatvorení četu [1]
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
        saveData(this, "isChatOn", "0");
    }



}
