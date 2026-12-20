package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.SubCategoryListAdapter;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;


public class SubCategoryListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_sub_category;
    private RelativeLayout rl_Loader;
    private String category_id;

    private androidx.appcompat.widget.AppCompatButton submit_btn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_category_list);
        findId();
        category_id = getIntent().getExtras().getString("category_id");

        // --- PRIDANÝ LADIACI TOAST ---

        android.widget.Toast.makeText(this, "LADENIE: category_id je: " + category_id, android.widget.Toast.LENGTH_LONG).show();


        getSubCategoryCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_sub_category = findViewById(R.id.rv_sub_category);
        rl_Loader = findViewById(R.id.rl_Loader);
        submit_btn = findViewById(R.id.submit_btn); // Inicializácia

        back_btn.setOnClickListener(this);
        submit_btn.setOnClickListener(this); // Nastavenie kliknutia

    }

    @Override
    public void onClick(View v) {
        if (v == back_btn) {
            finish();
        }

        else if (v == submit_btn) {

            // Po úspešnom uložení plynule vyčistíme zásobník a vrátime sa na mapu [2]

            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();

        }

    }

    private void getSubCategoryCall(final View v) {
        //rl_Loader.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance().collection("categories")
                .document(category_id)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    rl_Loader.setVisibility(View.GONE);
                    if (documentSnapshot.exists()) {
                        List<String> subcategories = (List<String>) documentSnapshot.get("subcategories");
                        if (subcategories == null) subcategories = new ArrayList<>();

                        LinearLayoutManager manager = new LinearLayoutManager(SubCategoryListActivity.this);
                        manager.setOrientation(LinearLayoutManager.VERTICAL);
                        rv_sub_category.setLayoutManager(manager);

                        // Zavoláme adaptér s ID kategórie a zoznamom z Firestore
                        SubCategoryListAdapter categoryListAdapter = new SubCategoryListAdapter(SubCategoryListActivity.this, category_id, subcategories);
                        rv_sub_category.setAdapter(categoryListAdapter);

                    } else {
                        CustomSnakbar.showSnakabar(SubCategoryListActivity.this, v, "Kategória nebola nájdená.");
                    }
                })
                .addOnFailureListener(e -> {
                    rl_Loader.setVisibility(View.GONE);
                    Log.e("SubCategory", "Firestore error", e);
                    CustomSnakbar.showSnakabar(SubCategoryListActivity.this, v, getString(R.string.connection_error));
                });
    }
}
