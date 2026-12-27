package com.ambitious.meetmeeplus.Service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import android.content.pm.ServiceInfo;

public class LocationService extends Service {
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private android.os.Handler heartbeatHandler;
    private Runnable heartbeatRunnable;


    // V LocationService.java uprav callback takto:

    @Override

    public void onCreate() {

        super.onCreate();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {

            @Override

            public void onLocationResult(LocationResult locationResult) {

                if (locationResult == null) return;

                Location loc = locationResult.getLastLocation();

                if (loc != null) {

                    // Spustenie zápisu do Firestore na pozadí

                    saveLocationToFirestore(loc.getLatitude(), loc.getLongitude());

                }

            }

        };

    }

    // A pod onCreate() pridaj túto novú metódu:

    private void saveLocationToFirestore(double lat, double lng) {
        String userId = com.ambitious.meetmeeplus.App.MySharedPref.getData(this, "user_id", "");
        if (userId.isEmpty()) return;

        com.google.firebase.firestore.GeoPoint geoPoint = new com.google.firebase.firestore.GeoPoint(lat, lng);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("public_location", geoPoint);
        data.put("updated_at", com.google.firebase.Timestamp.now());
        data.put("is_online", true);

        // 🛠️ KĽÚČOVÝ FIX: Zápis času aktivity udrží používateľa online aj v standby režime!
        data.put("last_active", System.currentTimeMillis());

        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(userId)
                .set(data, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> android.util.Log.d("LocationService", "Location and heartbeat saved successfully!"))
                .addOnFailureListener(e -> android.util.Log.e("LocationService", "Failed to save data: " + e.getMessage()));
    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, "LocationChannel")
                .setContentTitle("MeetMee-Plus")
                .setContentText("Searching for nearby users...")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        // KĽÚČOVÁ OPRAVA PRE ANDROID 14+: Odovzdanie typu služby priamo v kóde
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        } else {
            startForeground(1, notification);
        }

        startLocationUpdates();

        // 🛠️ OPRAVA: Volanie časovača musí byť PRED returnom!
        startBackgroundHeartbeat();

        // 🛠️ OPRAVA: Return musí byť úplne posledným riadkom v tejto metóde!
        // 🛠️ KĽÚČOVÝ FIX: Zmena zo START_STICKY na START_NOT_STICKY!

        return START_NOT_STICKY;
    }




    private void startLocationUpdates() {
        LocationRequest req = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(2000) // 2 sekundy (maximum performance)
                .setFastestInterval(1000) // 1 sekunda
                .setSmallestDisplacement(3f); // 3 metre (displacement in meters)
        try {
            fusedLocationClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
        } catch (SecurityException ignored) {}
    }


    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("LocationChannel", "Location Service", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        fusedLocationClient.removeLocationUpdates(locationCallback);

        if (heartbeatHandler != null && heartbeatRunnable != null) {
            heartbeatHandler.removeCallbacks(heartbeatRunnable);
        }

    }

    @Nullable @Override public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);

        String userId = com.ambitious.meetmeeplus.App.MySharedPref.getData(this, "user_id", "");
        if (!userId.isEmpty()) {
            // Nastavíme používateľa ako offline hneď pri zatvorení aplikácie
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("users").document(userId)
                    .update("is_online", false);
        }
        stopSelf(); // Úplne zastavíme službu na pozadí
    }

    private void startBackgroundHeartbeat() {
        heartbeatHandler = new android.os.Handler();
        heartbeatRunnable = new Runnable() {
            @Override
            public void run() {
                String userId = com.ambitious.meetmeeplus.App.MySharedPref.getData(LocationService.this, "user_id", "");
                if (!userId.isEmpty()) {
                    // 🛠️ KĽÚČOVÝ FIX: Zapisujeme čas aktivity AJ stav online naraz!
                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("users").document(userId)
                            .update("last_active", System.currentTimeMillis(), "is_online", true);

                    android.util.Log.d("LocationService", "Background heartbeat and online status sent successfully!");
                }
                heartbeatHandler.postDelayed(this, 60000); // Spustiť znova o 60 sekúnd
            }
        };
        heartbeatHandler.post(heartbeatRunnable);
    }



}
