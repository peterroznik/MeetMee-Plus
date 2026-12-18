package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ambitious.meetmeeplus.R;

public class SubscriptionActivity extends AppCompatActivity {

    private Button btn_gpay;
    private ImageView back_btn; // Ak máš v XML tlačidlo späť
    private String user_id;

    private ImageView  close_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Nastavenie viditeľnej a modrej systémovej lišty telefónu (Status Bar)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {

            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));

        }


        setContentView(R.layout.activity_subscription);

        user_id = getData(this, "user_id", "");

        findId(); // Inicializuje prvky z XML

        // Nastavenie akcie po kliknutí na Google Pay
        btn_gpay.setOnClickListener(v -> {
            // Tu prepojíš platbu (napr. cez Stripe alebo Braintree SDK, ktoré v Android aplikáciách podporujú platby cez Google Pay)
            Toast.makeText(this, "Google Pay payment initiated!", Toast.LENGTH_SHORT).show();
        });
    }

    private void findId() {

        btn_gpay = findViewById(R.id.btn_gpay);

        back_btn = findViewById(R.id.back_btn);

        //nechame iba sipku spat
        //close_btn = findViewById(R.id.close_btn);



        // Tlačidlo späť zatvorí aktivitu

        if (back_btn != null) {

            back_btn.setOnClickListener(v -> finish());

        }



        // Krížik taktiež zatvorí aktivitu

        if (close_btn != null) {

            close_btn.setOnClickListener(v -> finish());

        }

    }

}
