package com.ambitious.meetmeeplus.Activity;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.ambitious.meetmeeplus.App.TtsHelper;
import com.ambitious.meetmeeplus.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.functions.FirebaseFunctions;

import java.util.HashMap;
import java.util.Map;



public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    // 1. Na vrch triedy MainActivity.java pridaj premennú pre tvoj vlastný marker

    private Marker myCurrentLocationMarker = null;

    private GoogleMap mMap;
    private FirebaseFirestore db;
    private AlertDialog activeDialog; // Referencia na popup pre synchrónne zatváranie

    // Globálna premenná v triede (napr. na vrchu HomeActivity.java), aby sme si pamätali posledný uložený bod
     private Location lastSavedLocation = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_map);
        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        // OPRAVA: Jedna čistá deklarácia s tvojou inteligentnou logikou
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location currentLocation = locationResult.getLastLocation();
                if (currentLocation == null) return;

                // --- PLYNULÝ POHYB VLASTNÉHO MARKERA NA MAPE ---
                // Tento kód beží pri každej zmene polohy (aj o 1 meter), aby sa marker hýbal hladko
                double myLat = currentLocation.getLatitude();
                double myLng = currentLocation.getLongitude();
                LatLng myLatLng = new LatLng(myLat, myLng);

                if (myCurrentLocationMarker == null) {
                    // Prvé vykreslenie vlastného markera bez kruhu
                    myCurrentLocationMarker = mMap.addMarker(new MarkerOptions()
                            .position(myLatLng)
                            .title("Moja presná poloha")
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
                } else {
                    // Každý ďalší krok len plynule posunie marker na novú súradnicu
                    myCurrentLocationMarker.setPosition(myLatLng);
                }
                // -----------------------------------------------

                // Ak nemáme žiadnu predchádzajúcu polohu, uložíme štartovaciu do Firestore a končíme
                if (lastSavedLocation == null) {
                    lastSavedLocation = currentLocation;
                    saveLocationToFirestore(currentLocation.getLatitude(), currentLocation.getLongitude());
                    return;
                }

                // Výpočet vzdialenosti od posledného uloženia v metroch
                float distanceMoved = lastSavedLocation.distanceTo(currentLocation);

                // OPTIMALIZÁCIA PRE MOBILY NA STOLE:
                // Ak je posun menší ako 3 metre, ukladanie do Firestore sa preskočí
                if (distanceMoved < 3) {
                    return;
                }

                // Ak sme prekonali 3 metre, zapíname meranie rýchlosti a vyhodnocujeme pre Firestore
                float speedKmH = currentLocation.getSpeed() * 3.6f;
                boolean shouldUpdate = false;

                if (speedKmH < 50) {
                    // 1. CHÔDZA / POHYB PEŠO (menej ako 50 km/h)
                    shouldUpdate = true;
                } else if (speedKmH >= 50 && speedKmH < 150) {
                    // 2. AUTO (50 až 150 km/h) -> Tu vyžadujeme posun aspoň 50 metrov
                    if (distanceMoved >= 50) {
                        shouldUpdate = true;
                    }
                } else if (speedKmH >= 150) {
                    // 3. VYSOKÁ RÝCHLOSŤ (nad 150 km/h) -> Tu vyžadujeme posun aspoň 200 metrov
                    if (distanceMoved >= 200) {
                        shouldUpdate = true;
                    }
                }

                // Ak boli splnené rýchlostné limity, zapíšeme novú polohu do Firestore
                if (shouldUpdate) {
                    lastSavedLocation = currentLocation;
                    saveLocationToFirestore(currentLocation.getLatitude(), currentLocation.getLongitude());
                }
            }
        };



        startLocationUpdates();

        // Spustenie počúvania matches pre tvoje UID
        String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        listenToMatches(myUid);
    }


    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // VYNÚTENÉ VYPNUTIE: Ak nevieme nájsť, kde sa to zapína, tento riadok to hneď po načítaní mapy natvrdo vypne!

        try {

            mMap.setMyLocationEnabled(false);

        } catch (SecurityException ignored) {}


        loadUsersFromFirestore();
    }

    private void loadUsersFromFirestore() {
        db.collection("users").addSnapshotListener((snapshots, e) -> {
            if (e != null || snapshots == null) return;
            mMap.clear();
            for (QueryDocumentSnapshot doc : snapshots) {
                GeoPoint loc = doc.getGeoPoint("public_location");
                if (loc != null) {
                    drawUserCircleAndMarker(new LatLng(loc.getLatitude(), loc.getLongitude()), doc.getString("username"));
                }
            }
        });
    }

    private void drawUserCircleAndMarker(LatLng latLng, String username) {
        // KRUH ODSTRÁNENÝ: Vymazali sme odtiaľto riadok s mMap.addCircle(...)

        View markerView = getLayoutInflater().inflate(R.layout.view_custom_marker, null);

        //TextView txtUsername = markerView.findViewById(R.id.marker_username);   //  24.12.2026
        //if (txtUsername != null) txtUsername.setText(username);

        markerView.measure(View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(150, View.MeasureSpec.EXACTLY));
        markerView.layout(0, 0, markerView.getMeasuredWidth(), markerView.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(markerView.getMeasuredWidth(), markerView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        markerView.draw(new Canvas(bitmap));

        mMap.addMarker(new MarkerOptions().position(latLng).icon(BitmapDescriptorFactory.fromBitmap(bitmap)).anchor(0.5f, 0.5f));
    }


    private void startLocationUpdates() {
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000).setMinUpdateIntervalMillis(5000).build();
        try { fusedLocationClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper()); } catch (SecurityException ignored) {}
    }

    private void callUpdateLocation(double lat, double lng) {
        Map<String, Object> data = new HashMap<>();
        data.put("latitude", lat); data.put("longitude", lng);
        FirebaseFunctions.getInstance().getHttpsCallable("updateLocation").call(data);
    }

    private void listenToMatches(String currentUserId) {
        db.collection("matches")
                .where(Filter.or(Filter.equalTo("user1", currentUserId), Filter.equalTo("user2", currentUserId)))
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        String matchId = dc.getDocument().getId();
                        String status = dc.getDocument().getString("status");

                        if (dc.getType() == DocumentChange.Type.ADDED || dc.getType() == DocumentChange.Type.MODIFIED) {

                            if ("distance_matched".equals(status)) {
                                showDistanceMatchPopup(matchId);

                            } else if ("interests_matched".equals(status)) {

                                // 🎙️ Prehrá: "You share common interests!" / "Máte spoločné záujmy!"

                                TtsHelper.getInstance(MainActivity.this).speakEvent(MainActivity.this, "match_interests");

                                // Tu môžeš zobraziť rovnaký alebo iný popup pre záujmy

                            } else if ("chat_active".equals(status)) {
                                if (activeDialog != null) activeDialog.dismiss();
                                startChatActivity(matchId);
                            } // ... predošlý kód v listenToMatches ...

                            } else if ("chat_active".equals(status)) {
                            // 🎙️ Prehrá: "Incoming chat request!" / "Prichádzajúca požiadavka na čet!"
                            TtsHelper.getInstance(MainActivity.this).speakEvent(MainActivity.this, "incoming_chat");

                            if (activeDialog != null) activeDialog.dismiss();
                            startChatActivity(matchId);

                        }  else if (dc.getType() == DocumentChange.Type.REMOVED) {
                        // Ak bol zápis zmazaný z Firestore (stlačil Decline/Exit), zatvorí popup obom!
                        if (activeDialog != null) { activeDialog.dismiss(); activeDialog = null; }
                             }
// ...


                    }
                });
    }

    private void showDistanceMatchPopup(String matchId) {
        if (activeDialog != null) activeDialog.dismiss();

        View view = getLayoutInflater().inflate(R.layout.dialog_distance_match, null);
        ImageView imgProfile = view.findViewById(R.id.img_profile_icon);
        Button btnOkSave = view.findViewById(R.id.btn_ok_save);

        activeDialog = new AlertDialog.Builder(this).setView(view).setCancelable(false).create();

        imgProfile.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, imgProfile);
            popup.getMenu().add("Zobraz Profil");
            popup.getMenu().add("Start Chat");
            popup.setOnMenuItemClickListener(item -> {

                /*if ("Zobraz Profil".equals(item.getTitle())) {
                    startActivity(new android.content.Intent(this, ProfileActivity.class));
                } else {
                    db.collection("matches").document(matchId).update("status", "chat_active");
                }*/

                if ("Zobraz Profil".equals(item.getTitle())) {

                    // Zistíme ID druhého používateľa tak, že z matchId vymažeme tvoje ID a podčiarkovník

                    String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();

                    String otherUserId = matchId.replace(myUid, "").replace("_", "");


                    android.content.Intent intent = new android.content.Intent(MainActivity.this, ProfileActivity.class);

                    intent.putExtra("OTHER_USER_ID", otherUserId); // Odovzdáme ID do novej aktivity

                    startActivity(intent);

                }


                return true;
            });
            popup.show();
        });

        btnOkSave.setOnClickListener(v -> {
            Map<String, Object> hist = new HashMap<>();
            hist.put("matchId", matchId); hist.put("savedAt", Timestamp.now());
            db.collection("history").add(hist).addOnSuccessListener(ref -> {
                db.collection("matches").document(matchId).delete();
            });
        });

        activeDialog.show();

        TtsHelper.getInstance(this).speakEvent(this, "match_distance");

    }

    private void startChatActivity(String matchId) {
        startActivity(new android.content.Intent(this, ChatActivity.class).putExtra("MATCH_ID", matchId));
    }

    private void triggerDistanceMatch(String u1, String u2) {
        String matchId = u1.compareTo(u2) < 0 ? u1 + "_" + u2 : u2 + "_" + u1;
        Map<String, Object> m = new HashMap<>();
        m.put("user1", u1); m.put("user2", u2); m.put("status", "distance_matched"); m.put("timestamp", Timestamp.now());
        db.collection("matches").document(matchId).set(m);
    }

    private void saveLocationToFirestore(double lat, double lng) {
        String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (myUid == null) return;

        GeoPoint geoPoint = new GeoPoint(lat, lng);

        Map<String, Object> data = new HashMap<>();

        data.put("public_location", geoPoint);


        db.collection("users").document(myUid)

                .set(data, SetOptions.merge())

                .addOnSuccessListener(aVoid -> Log.d("MainActivity", "Poloha úspešne zapísaná do Firestore!"))

                .addOnFailureListener(e -> Log.e("MainActivity", "Chyba pri zápise polohy", e));

    }

}
