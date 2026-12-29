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
import android.widget.Toast;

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
import java.util.Locale;
import java.util.Map;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Marker myCurrentLocationMarker = null;
    private GoogleMap mMap;
    private FirebaseFirestore db;
    private AlertDialog activeDialog;
    private Location lastSavedLocation = null;

    // ⏱️ Sleduje prvé načítanie Firestore dát pre okamžité preskočenie starej histórie
    private boolean isFirstSnapshot = true;

    // 🎙️ Sleduje pripravenosť rečového modulu
    private boolean isTtsInitialized = false;
    private int ttsRetryCount = 0;

    // 🎙️ Priama lokálna inicializácia TextToSpeech
    private android.speech.tts.TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        db = FirebaseFirestore.getInstance();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Vynútime spoľahlivý Google balíček, aby sme obišli nekompatibilné Huawei moduly!
        tts = new android.speech.tts.TextToSpeech(this, status -> {
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                isTtsInitialized = true; // 🎙️ MODUL JE PRIPRAVENÝ!
                tts.setLanguage(Locale.US);
            }
        }, "com.google.android.tts");

        // 🔬 DIAGNOSTIKA: Bezpečne spustená až po úspešnom naštartovaní modulu (o 3 sekundy)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (tts != null) {
                int availability = tts.isLanguageAvailable(new Locale("sk", "SK"));
                if (availability == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || availability == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TtsDiag", "Slovenský hlasový balíček nie je nainštalovaný v mobile!");
                    Toast.makeText(this, "MeetMee-Plus: Chýba slovenský hlas! Stiahni si ho v nastaveniach Prevod textu na reč.", Toast.LENGTH_LONG).show();
                } else {
                    Log.d("TtsDiag", "Slovenský hlasový balíček je plne pripravený.");
                }
            }
        }, 3000);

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

        mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
                .anchor(0.5f, 0.5f));
    }

    private void startLocationUpdates() {
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .build();
        try {
            fusedLocationClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
        } catch (SecurityException ignored) {}
    }

    private void callUpdateLocation(double lat, double lng) {
        Map<String, Object> data = new HashMap<>();
        data.put("latitude", lat);
        data.put("longitude", lng);
        FirebaseFunctions.getInstance().getHttpsCallable("updateLocation").call(data);
    }


    private void listenToMatches(String currentUserId) {
        db.collection("matches")
                .where(Filter.or(Filter.equalTo("user1", currentUserId), Filter.equalTo("user2", currentUserId)))
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    // 🛠️ KĽÚČOVÁ OPRAVA: Prvé načítanie odignorujeme, každé ďalšie už vyvolá popup a zvuk!
                    boolean ignoreTrigger = isFirstSnapshot;
                    isFirstSnapshot = false;

                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        String matchId = dc.getDocument().getId();
                        String status = dc.getDocument().getString("status");

                        if (ignoreTrigger) {
                            continue; // Ignorujeme starú históriu pri prvom načítaní dát
                        }

                        if (dc.getType() == DocumentChange.Type.ADDED || dc.getType() == DocumentChange.Type.MODIFIED) {
                            if ("distance_matched".equals(status)) {
                                showDistanceMatchPopup(matchId);
                            } else if ("interests_matched".equals(status)) {
                                // 🎙️ Lokálny match zatiaľ voláme s prázdnymi parametrami
                                speakDirect("interests_match", "", "");
                            } else if ("chat_active".equals(status)) {
                                speakDirect("incoming_chat", "", "");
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

        // 🎙️ Prehrá: "You have a match nearby!"
        speakDirect("nearby_match", "", "");
    }

    // 🎙️ Hlasový výstup s asynchrónnym čakaním na hlavnom vlákne
    private void speakDirect(String type, String username, String body) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (tts == null) return;

            // ⏱️ OCHRANA: Ak modul ešte neštartoval, počkáme 1.5 sekundy (max 3-krát)
            if (!isTtsInitialized) {
                if (ttsRetryCount < 3) {
                    ttsRetryCount++;
                    Log.w("MainActivity", "Čakám na štart tts (pokus " + ttsRetryCount + ")...");
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        speakDirect(type, username, body);
                    }, 1500);
                } else {
                    ttsRetryCount = 0;
                }
                return;
            }
            ttsRetryCount = 0;

            String langCode = getData(this, "lng", "en").trim().toLowerCase();
            Locale locale = getLocaleForCode(langCode);
            String textToSpeak = getEventText(langCode, type, username, body);

            // Diagnostický Toast na overenie prekladu priamo v popredí
            Toast.makeText(MainActivity.this, "TTS Debug: typ=[" + type + "] -> hláška=[" + textToSpeak + "]", Toast.LENGTH_LONG).show();

            int result = tts.setLanguage(locale);

            // Ochrana podla SelectLanguage: ak v mobile chýba slovenský hlas, vnútime EN (Locale.US) ako default
            if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.US);
                textToSpeak = getEventText("en", type, username, body);
            }

            tts.speak(textToSpeak, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MainActivityTTS");

            Log.d("MainActivity_TTS", "=== HLAS V POPREDÍ === Typ: [" + type + "] | Jazyk: [" + langCode + "] | Text: [" + textToSpeak + "]");
        });
    }

    private Locale getLocaleForCode(String langCode) {
        switch (langCode) {
            case "en": return Locale.US;
            case "sk": return new Locale("sk", "SK");
            case "cs": return new Locale("cs", "CZ");
            case "de": return Locale.GERMAN;
            case "es": return new Locale("es", "ES");
            case "fr": return Locale.FRENCH;
            case "it": return Locale.ITALIAN;
            case "pl": return new Locale("pl", "PL");
            case "hu": return new Locale("hu", "HU");
            case "ru": return new Locale("ru", "RU");
            case "uk": return new Locale("uk", "UA");
            default: return Locale.US;
        }
    }

    // 🎙️ Lokalizované hlášky s dynamickými parametrami (Meno, vzdialenosť, zhodné záujmy)
    private String getEventText(String lang, String type, String username, String body) {
        String u = (username == null || username.trim().isEmpty()) ?
                (lang.equals("sk") ? "niekto" : (lang.equals("cs") ? "někdo" : "someone")) : username;

        String d = (body == null || body.trim().isEmpty()) ? "0" : body;

        switch (lang) {
            case "sk":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Máš zhodu nablízku s používateľom " + u + ", vzdialenosť: " + d + ", pozri sa na mobil.";
                    case "interests_match":
                    case "match_interests":
                        return "Máš zhodu v záujmoch s používateľom " + u + ": záujmy: " + d + " - pozri sa na mobil.";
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
                        return "Máš shodu nablízku s uživatelem " + u + ", vzdálenost: " + d + ", podívej se na mobil.";
                    case "interests_match":
                    case "match_interests":
                        return "Máš shodu v zájmech s uživatelem " + u + ": zájmy: " + d + " - podívej se na mobil.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Příchozí požadavek na chat! Uživatel " + u + " s tebou chce chatovat, přijmout nebo odmítnout?";
                    default:
                        return "Máš nové okno ke schválení! Otevři si mobil a přečti si ho.";
                }
            case "de":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Du hast ein Match in der Nähe mit dem Benutzer " + u + ", Entfernung: " + d + ", schau auf dein Handy.";
                    case "interests_match":
                    case "match_interests":
                        return "Ein Übereinstimmung der Interessen wurde mit dem Benutzer " + u + " erkannt: Interessen: " + d + " - schau auf dein Handy.";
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
                        return "¡Tienes una coincidencia cerca con el usuario " + u + ", distancia: " + d + ", mira en tu móvil.";
                    case "interests_match":
                    case "match_interests":
                        return "Se ha detectado una coincidencia de intereses con el usuario " + u + ": intereses: " + d + " - mira en tu móvil.";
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
                        return "Tu as un match à proximité avec l'utilisateur " + u + ", distance : " + d + ", regarde sur ton mobile.";
                    case "interests_match":
                    case "match_interests":
                        return "Une correspondance d'intérêts a été détectée avec l'utilisateur " + u + " : intérêts : " + d + " - regarde sur ton mobile.";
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
                        return "Hai un match nelle vicinanze con l'utente " + u + ", distanza: " + d + ", guarda sul tuo cellulare.";
                    case "interests_match":
                    case "match_interests":
                        return "È stata rilevata una corrispondenza di interessi con l'utente " + u + ": interessi: " + d + " - guarda sul tuo cellulare.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Richiesta di chat in arrivo! L'utente " + u + " vuole chattare con te, accettare o rifiutare?";
                    default:
                        return "Hai una nuova finestra di approvazione - apri il cellulare e leggila.";
                }
            case "pl":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Masz dopasowanie w pobliżu z użytkownikiem " + u + ", odległość: " + d + ", spójrz na telefon.";
                    case "interests_match":
                    case "match_interests":
                        return "Wykryto dopasowanie zainteresowań z użytkownikiem " + u + ": zainteresowania: " + d + " - spójrz na telefon.";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Przychodzące zaproszenie do czatu! Użytkownik " + u + " chce z tobą porozmawiać, zaakceptować czy odrzucić?";
                    default:
                        return "Masz nowe okienko do zatwierdzenia - otwórz telefon i przeczytaj je.";
                }
            case "hu":
                switch (type) {
                    case "nearby_match":
                    case "match_distance":
                        return "Találatod van a közelben " + u + " felhasználóval, távolság: " + d + ", nézd meg a mobilodat.";
                    case "interests_match":
                    case "match_interests":
                        return "Érdeklődési kör egyezést észleltünk " + u + " felhasználóval: érdeklődési körök: " + d + " - nézd meg a mobilodat.";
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
                        return "У тебя совпадение поблизости с пользователем " + u + ", расстояние: " + d + ", посмотри в телефон.";
                    case "interests_match":
                    case "match_interests":
                        return "Обнаружено совпадение интересов с пользователем " + u + ": интересы: " + d + " - посмотри в телефон.";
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
                        return "У тебе є збіг поблизу з користувачем " + u + ", відстань: " + d + ", подивись у телефон.";
                    case "interests_match":
                    case "match_interests":
                        return "Виявлено збіг інтересів з користувачем " + u + ": інтереси: " + d + " - подивись у телефон.";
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
                        return "You have a match nearby, with user " + u + ", distance: " + d + ", look on your mobile";
                    case "interests_match":
                    case "match_interests":
                        return "You have interests match detected with user " + u + ": interests: " + d + " - look on mobile";
                    case "incoming_chat":
                    case "chat_active":
                    case "new_message":
                        return "Incoming chat request! User " + u + " wants to start chat with you, accept or dismiss?";
                    default:
                        return "You have new popup window - please open your mobile and read it";
                }
        }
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

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
