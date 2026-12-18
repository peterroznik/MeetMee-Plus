package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.CategoryListAdapter;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

// POZOR: Trieda musí byť teraz PUBLIC
public class CategoryListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_category;
    private RelativeLayout rl_Loader;
    private String type;
    //private AppCompatButton submit_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_list);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }

        findId();
        type = getIntent().getExtras().getString("type");
        getCategoryCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_category = findViewById(R.id.rv_category);
        rl_Loader = findViewById(R.id.rl_Loader);
        //submit_btn = findViewById(R.id.submit_btn);

        back_btn.setOnClickListener(this);
        //submit_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } /*else if (view == submit_btn) {
            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }*/
    }

    private void getCategoryCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance().collection("categories")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    rl_Loader.setVisibility(View.GONE);
                    Log.e("Get Category", "---->Success from Firestore");

                    List<com.ambitious.meetmeeplus.Result.CategoryResult> formattedList = new ArrayList<>();

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        com.ambitious.meetmeeplus.Result.CategoryResult category = new com.ambitious.meetmeeplus.Result.CategoryResult();
                        category.setCategoryId(doc.getId());
                        category.setCategoryName(doc.getString("name"));
                        formattedList.add(category);
                    }

                    LinearLayoutManager manager = new LinearLayoutManager(CategoryListActivity.this);
                    manager.setOrientation(LinearLayoutManager.VERTICAL);
                    rv_category.setLayoutManager(manager);

                    CategoryListAdapter categoryListAdapter = new CategoryListAdapter(CategoryListActivity.this, formattedList, type);
                    rv_category.setAdapter(categoryListAdapter);
                })
                .addOnFailureListener(e -> {
                    rl_Loader.setVisibility(View.GONE);
                    Log.e("Get Category", "Firestore error", e);
                    CustomSnakbar.showSnakabar(CategoryListActivity.this, v, getString(R.string.connection_error));
                });
    }
}
