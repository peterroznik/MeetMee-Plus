package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import com.ambitious.meetmeeplus.R;

public class SplashActivity extends AppCompatActivity {

    private String[] permissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CALL_PHONE};
    private ImageView image;

    private boolean isTransitioning = false; // Poistka proti viacnásobnému spusteniu

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

            // --- DEFINITÍVNA OPRAVA REŠTARTU NA SPLASH OBRAZOVKE ---

            if (!isTaskRoot()) {

                finish(); // Ak už aplikácia beží na pozadí, okamžite zatvoríme logo

                return;   // A nepokračujeme ďalej

            }


            // ... tvoj pôvodný kód pre zobrazenie splash loga ...

        com.google.firebase.firestore.FirebaseFirestore.setLoggingEnabled(true);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_splash);
        image = findViewById(R.id.image);
        Animation animation = AnimationUtils.loadAnimation(SplashActivity.this, R.anim.rotate_move_down);
        image.startAnimation(animation);
        askPermission();



    }
    private void askPermission() {

        ActivityCompat.requestPermissions(SplashActivity.this, permissions, 1);

        // Pridanie do tvojho úvodného overovania oprávnení:

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {

            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)

                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {



                // 🛠️ Systémové vyžiadanie povolenia pre notifikácie (Android 13+)

                androidx.core.app.ActivityCompat.requestPermissions(this,

                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);

            }

        }


    }

    private void afterPermission() {

        if (isTransitioning) return; // Ak už prechod prebieha, ignorujeme ostatné volania! [1]

        isTransitioning = true; // Označíme, že prechod sa spustil



        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                image = findViewById(R.id.image);
                Animation animation = AnimationUtils.loadAnimation(SplashActivity.this, R.anim.zoom_in);
                image.startAnimation(animation);

                /*
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        String ldata = getData(SplashActivity.this, "ldata", null);
                        String userId = getData(SplashActivity.this, "user_id", null);

                        if (ldata != null && userId != null && !userId.isEmpty()) {
                            // Prihlásený -> ideme na mapu [1]
                            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            // Neprihlásený -> Ideme PRIAMO na Login! Bez zdržiavania [1].
                            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                            finish();
                        }
                    }
                }, 0);  */

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        String ldata = getData(SplashActivity.this, "ldata", null);
                        String userId = getData(SplashActivity.this, "user_id", null);
                        String lng = getData(SplashActivity.this, "lng", null); // 🛠️ Načítame uložený jazyk

                        if (lng == null || lng.isEmpty()) {
                            // 1. Ak nie je vybraný jazyk (prvý štart po inštalácii), ideme na výber jazyka!
                            startActivity(new Intent(SplashActivity.this, SelectLanguageActivity.class));
                            finish();
                        } else if (ldata != null && userId != null && !userId.isEmpty()) {
                            // 2. Ak je prihlásený, ideme rovno na domovskú obrazovku
                            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            // 3. Ak je odhlásený, ale jazyk už vybral, ideme rovno na Login
                            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                            finish();
                        }
                    }
                }, 0);

            }
        }, 0);
    }



    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 1: {
                if (grantResults.length > 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    afterPermission();
                } else {
                    askPermission();
                }
                return;
            }

        }
    }
}