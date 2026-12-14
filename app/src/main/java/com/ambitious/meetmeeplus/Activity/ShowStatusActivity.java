package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.Adapter.StatusListAdapter;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ShowStatusActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private TextView edit_tv;
    private RelativeLayout rl_Loader;
    private String user_id;
    private RecyclerView rv_status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_status);
        findId();
        //user_id = getData(this, "1797203513177", "");
        user_id = "1797203513177"; // <--- Zápis priamo do premennej bez SharedPreferences!

    }

    @Override
    protected void onResume() {
        super.onResume();
        getProfileCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        edit_tv = findViewById(R.id.edit_tv);
        rl_Loader = findViewById(R.id.rl_Loader);
        rv_status = findViewById(R.id.rv_status);

        back_btn.setOnClickListener(this);
        edit_tv.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == edit_tv) {
            startActivity(new Intent(getApplicationContext(), CategoryListActivity.class).putExtra("type", "old"));
        }
    }

    private void getProfileCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);

        // 1. KONTROLA USER_ID
        if (user_id == null || user_id.isEmpty()) {
            rl_Loader.setVisibility(View.GONE);
            android.widget.Toast.makeText(ShowStatusActivity.this,
                    "DEBUG: Chyba! user_id v SharedPreferences je PRÁZDNY!",
                    android.widget.Toast.LENGTH_LONG).show();
            return;
        }

        android.widget.Toast.makeText(ShowStatusActivity.this,
                "DEBUG: Načítavam profil z Firestore pre ID: " + user_id,
                android.widget.Toast.LENGTH_SHORT).show();

        // 2. NAČÍTANIE Z FIRESTORE
        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject object) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (object.has("questionsGroup")) {
                        JSONArray array = object.getJSONArray("questionsGroup");

                        LinearLayoutManager manager = new LinearLayoutManager(ShowStatusActivity.this);
                        manager.setOrientation(LinearLayoutManager.VERTICAL);
                        rv_status.setLayoutManager(manager);

                        StatusListAdapter userListAdapter = new StatusListAdapter(ShowStatusActivity.this, array);
                        rv_status.setAdapter(userListAdapter);

                        android.widget.Toast.makeText(ShowStatusActivity.this,
                                "DEBUG: Záujmy úspešne načítané z Firestore!",
                                android.widget.Toast.LENGTH_SHORT).show();
                    } else {
                        android.widget.Toast.makeText(ShowStatusActivity.this,
                                "DEBUG: Profil úspešný, ale 'questionsGroup' v databáze chýba.",
                                android.widget.Toast.LENGTH_LONG).show();
                        rv_status.setAdapter(new StatusListAdapter(ShowStatusActivity.this, new JSONArray()));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    android.widget.Toast.makeText(ShowStatusActivity.this,
                            "DEBUG JSON CHYBA: " + e.getMessage(),
                            android.widget.Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                // Zobrazenie presnej Firestore chyby
                android.widget.Toast.makeText(ShowStatusActivity.this,
                        "DEBUG FIRESTORE CHYBA: " + errorMessage,
                        android.widget.Toast.LENGTH_LONG).show();
                CustomSnakbar.showErrorSnakabar(ShowStatusActivity.this, v, errorMessage);
            }
        });
    }


}
