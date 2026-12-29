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
    private Marker myCurrentLocationMarker = null;
    private GoogleMap mMap;
    private FirebaseFirestore db;
    private AlertDialog activeDialog;
    private Location lastSavedLocation = null;

    private boolean isFirstSnapshot = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        db = FirebaseFirestore.getInstance();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location currentLocation = locationResult.getLastLocation();
                if (currentLocation == null) return;

                double myLat = currentLocation.getLatitude();
                double myLng = currentLocation.getLongitude();
                LatLng myLatLng = new LatLng(myLat, myLng);

                if (myCurrentLocationMarker == null) {
                    myCurrentLocationMarker = mMap.addMarker(new MarkerOptions()
                            .position(myLatLng)
                            .title("Moja presná poloha")
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
                } else {
                    myCurrentLocationMarker.setPosition(myLatLng);
                }

                if (lastSavedLocation == null) {
                    lastSavedLocation = currentLocation;
                    saveLocationToFirestore(currentLocation.getLatitude(), currentLocation.getLongitude());
                    return;
                }

                float distanceMoved = lastSavedLocation.distanceTo(currentLocation);
                if (distanceMoved < 3) return;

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
                    saveLocationToFirestore(currentLocation.getLatitude(), currentLocation.getLongitude());
                }
            }
        };

        startLocationUpdates();
        String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        listenToMatches(myUid);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        try { mMap.setMyLocationEnabled(false); } catch (SecurityException ignored) {}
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
        View markerView = getLayoutInflater().inflate(R.layout.view_custom_marker, null);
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

                        boolean ignoreTrigger = isFirstSnapshot;
                        isFirstSnapshot = false;

                        if (ignoreTrigger) {
                            continue;
                        }

                        if (dc.getType() == DocumentChange.Type.ADDED || dc.getType() == DocumentChange.Type.MODIFIED) {
                            if ("distance_matched".equals(status)) {
                                showDistanceMatchPopup(matchId);
                            } else if ("chat_active".equals(status)) {
                                if (activeDialog != null) activeDialog.dismiss();
                                startChatActivity(matchId);
                            }
                        } else if (dc.getType() == DocumentChange.Type.REMOVED) {
                            if (activeDialog != null) { activeDialog.dismiss(); activeDialog = null; }
                        }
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
                if ("Zobraz Profil".equals(item.getTitle())) {
                    String myUid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
                    String otherUserId = matchId.replace(myUid, "").replace("_", "");
                    android.content.Intent intent = new android.content.Intent(MainActivity.this, ProfileActivity.class);
                    intent.putExtra("OTHER_USER_ID", otherUserId);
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

    // 🎙️ Lokalizované hlášky s dynamickým menom používateľa
    // 🎙️ Aktualizovaná metóda getEventText s pridanou poľštinou (PL)
    // 🎙️ Kompletných 11 jazykov s prekladom slova "niekto"
    private String getEventText(String lang, String type, String username) {
        // ⏱️ Poistka: Automatický preklad slova "niekto" pre všetkých 11 jazykov
        String u;
        switch (lang) {
            case "sk": u = (username == null || username.trim().isEmpty()) ? "niekto" : username; break;
            case "cs": u = (username == null || username.trim().isEmpty()) ? "někdo" : username; break;
            case "pl": u = (username == null || username.trim().isEmpty()) ? "ktoś" : username; break;
            case "de": u = (username == null || username.trim().isEmpty()) ? "jemand" : username; break;
            case "es": u = (username == null || username.trim().isEmpty()) ? "alguien" : username; break;
            case "fr": u = (username == null || username.trim().isEmpty()) ? "quelqu'un" : username; break;
            case "it": u = (username == null || username.trim().isEmpty()) ? "qualcuno" : username; break;
            case "hu": u = (username == null || username.trim().isEmpty()) ? "valaki" : username; break;
            case "ru": u = (username == null || username.trim().isEmpty()) ? "кто-то" : username; break;
            case "uk": u = (username == null || username.trim().isEmpty()) ? "хтось" : username; break;
            default: u = (username == null || username.trim().isEmpty()) ? "someone" : username; break;
        }

        switch (lang) {
            case "sk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš zhodu na blízku!";
                    case "interests_match":
                    case "match_interests":
                        return "Máte spoločné záujmy!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Prichádzajúca požiadavka na čet! Používateľ " + u + " s tebou chce četovať, prijať alebo odmietnuť?";
                    default:
                        return "Máš nové okno na schválenie! Otvor si mobil a prečítaj ho.";
                }
            case "cs":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš shodu nablízku!";
                    case "interests_match":
                    case "match_interests":
                        return "Máte společné zájmy!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Příchozí požadavek na chat! Uživatel " + u + " s tebou chce chatovat, přijmout nebo odmítnout?";
                    default:
                        return "Máš nové okno ke schválení! Otevři si mobil a přečti si ho.";
                }
            case "pl":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Masz dopasowanie w pobliżu!";
                    case "interests_match":
                    case "match_interests":
                        return "Macie wspólne zainteresowania!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Przychodzące zaproszenie do czatu! Użytkownik " + u + " chce z tobą porozmawiać, zaakceptować czy odrzucić?";
                    default:
                        return "Masz nowe okienko do zatwierdzenia! Otwórz telefon i przeczytaj je.";
                }
            case "de":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Du hast ein Match in der Nähe!";
                    case "interests_match":
                    case "match_interests":
                        return "Ihr habt gemeinsame Interessen!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Eingehende Chat-Anfrage! Der Benutzer " + u + " möchte mit dir chatten, annehmen oder ablehnen?";
                    default:
                        return "Du hast ein neues Genehmigungsfenster - öffne dein Handy und lies es.";
                }
            case "es":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "¡Tienes una coincidencia cerca!";
                    case "interests_match":
                    case "match_interests":
                        return "¡Tienen intereses comunes!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "¡Solicitud de chat entrante! El usuario " + u + " quiere chatear contigo, ¿aceptar o rechazar?";
                    default:
                        return "Tienes una nueva ventana de aprobación: abre tu móvil y léela.";
                }
            case "fr":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Tu as un match à proximité !";
                    case "interests_match":
                    case "match_interests":
                        return "Vous partagez des intérêts communs !";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Demande de chat entrante ! L'utilisateur " + u + " veut discuter avec toi, accepter ou refuser ?";
                    default:
                        return "Vous avez une nouvelle fenêtre d'approbation - ouvrez votre mobile et lisez-la.";
                }
            case "it":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Hai un match nelle vicinanze!";
                    case "interests_match":
                    case "match_interests":
                        return "Avete interessi in comune!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Richiesta di chat in arrivo! L'utente " + u + " vuole chattare con te, accettare o rifiutare?";
                    default:
                        return "Hai una nuova finestra di approvazione - apri il cellulare e leggila.";
                }
            case "hu":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Találatod van a közelben!";
                    case "interests_match":
                    case "match_interests":
                        return "Közös érdeklődési körötök van!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Bejövő csevegési kérelem! " + u + " felhasználó csevegni szeretne veled, elfogadod vagy elutasítod?";
                    default:
                        return "Új jóváhagyási ablakod van - nyisd meg a telefonodat és olvasd el.";
                }
            case "ru":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "У тебя совпадение поблизости!";
                    case "interests_match":
                    case "match_interests":
                        return "У вас общие интересы!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Входящий запрос в чат! Пользователь " + u + " хочет пообщаться с тобой, принять или отклонить?";
                    default:
                        return "У тебя новое окно для одобрения - открой телефон и прочитай его.";
                }
            case "uk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "У тебе є збіг поблизу!";
                    case "interests_match":
                    case "match_interests":
                        return "У вас спільні інтереси!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Вхідний запит у чат! Користувач " + u + " хоче поспілкуватися з тобою, прийняти чи відхилити?";
                    default:
                        return "У тебе нове вікно для схвалення - відкрий телефон і прочитай його.";
                }
            default: // Predvolená angličtina
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "You have a match nearby!";
                    case "interests_match":
                    case "match_interests":
                        return "You share common interests!";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Incoming chat request! User " + u + " wants to start chat with you, accept or dismiss?";
                    default:
                        return "You have new popup window - please open your mobile and read it";
                }
        }
    }



}
