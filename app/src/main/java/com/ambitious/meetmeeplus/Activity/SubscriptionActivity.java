package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.ambitious.meetmeeplus.R;

public class SubscriptionActivity extends AppCompatActivity {

    private Button btn_gpay;
    private ImageView back_btn;
    private String user_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Nastavenie modrej systémovej lišty
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        setContentView(R.layout.activity_subscription);
        user_id = getData(this, "user_id", "");

        findId();

        // Akcia po kliknutí na darovacie tlačidlo
        btn_gpay.setOnClickListener(v -> {
            // Tvoj Stripe platobný odkaz (Payment Link)
            // Pre testovací režim Stripe zvyčajne vygeneruje odkaz v tvare: https://buy.stripe.com/test_...
            // Pre ostrú prevádzku je to: https://buy.stripe.com/...

            // STRIPE LIVE
            String stripePaymentUrl = "https://buy.stripe.com/8x2bJ0csK2VYgma7Fw7wA02"; // ⬅️ Sem vlož celý odkaz zo Stripe dashboardu

            try {
                // Bezpečne otvoríme odkaz v predvolenom prehliadači v telefóne
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(stripePaymentUrl));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Nepodarilo sa otvoriť webový prehliadač.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void findId() {
        btn_gpay = findViewById(R.id.btn_gpay);
        back_btn = findViewById(R.id.back_btn);

        if (back_btn != null) {
            back_btn.setOnClickListener(v -> finish());
        }
    }
}
