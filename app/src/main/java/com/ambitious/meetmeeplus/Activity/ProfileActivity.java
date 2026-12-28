package com.ambitious.meetmeeplus.Activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private TextView txtProfileName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile); // Vytvor si jednoduchý layout s TextView id/txt_profile_name

        db = FirebaseFirestore.getInstance();
        txtProfileName = findViewById(R.id.txt_profile_name);

        // Chytíme ID druhého používateľa, ktoré poslal MainActivity
        String otherUserId = getIntent().getStringExtra("OTHER_USER_ID");

        if (otherUserId != null) {
            loadUserProfile(otherUserId);
        } else {
            Log.e("ProfileActivity", "Chyba: OTHER_USER_ID neprišlo z intentu.");
        }
    }

    private void loadUserProfile(String userId) {
        // Načítame dokument používateľa priamo z kolekcie "users"
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("username");

                        // Nastavíme meno do textového poľa v UI
                        if (txtProfileName != null && username != null) {
                            txtProfileName.setText(username);
                        }
                    } else {
                        Log.e("ProfileActivity", "Používateľ neexistuje vo Firestore.");
                    }
                })
                .addOnFailureListener(e -> Log.e("ProfileActivity", "Chyba načítania Firestore: " + e.getMessage()));
    }
}
