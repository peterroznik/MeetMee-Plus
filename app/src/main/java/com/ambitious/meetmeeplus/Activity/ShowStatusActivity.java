package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.Adapter.StatusListAdapter;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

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
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {

            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));

        }


        findId();

        user_id = getData(this, "user_id", "");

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
        //rl_Loader.setVisibility(View.VISIBLE);

        if (user_id == null || user_id.isEmpty()) {
            rl_Loader.setVisibility(View.GONE);
            android.widget.Toast.makeText(ShowStatusActivity.this, "DEBUG: Error! user_id is empty!", android.widget.Toast.LENGTH_LONG).show();
            return;
        }

        // 1. Načítame profil používateľa (jeho vybrané záujmy z "interests")
        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject userObj) {

                // 2. Načítame všetky kategórie z Firestore kolekcie "categories" [1]
                FirebaseFirestore.getInstance().collection("categories")
                        .get()
                        .addOnSuccessListener(queryDocumentSnapshots -> {
                            rl_Loader.setVisibility(View.GONE);
                            try {
                                // Načítame tvoje záujmy z plochého poľa vo Firestore
                                java.util.List<String> userInterests = new java.util.ArrayList<>();
                                if (userObj.has("interests")) {
                                    JSONArray interestsArray = userObj.getJSONArray("interests");
                                    for (int i = 0; i < interestsArray.length(); i++) {
                                        userInterests.add(interestsArray.getString(i));
                                    }
                                }

                                // Vytvoríme dynamický JSONArray, ktorý očakáva tvoj StatusListAdapter
                                JSONArray groupedArray = new JSONArray();

                                for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                                    String categoryName = doc.getString("name");
                                    List<String> subcategories = (List<String>) doc.get("subcategories");

                                    if (categoryName != null && subcategories != null) {
                                        JSONArray matchedQuestions = new JSONArray();

                                        // Skontrolujeme, ktoré záujmy z tejto kategórie si používateľ vybral
                                        for (String sub : subcategories) {
                                            if (userInterests.contains(sub)) {
                                                JSONObject questionObj = new JSONObject();
                                                questionObj.put("question_name", sub);
                                                matchedQuestions.put(questionObj);
                                            }
                                        }

                                        // Ak vybral aspoň jeden záujem, pridáme celú kategóriu do zoznamu!
                                        if (matchedQuestions.length() > 0) {
                                            JSONObject groupObj = new JSONObject();
                                            groupObj.put("category_name", categoryName);
                                            groupObj.put("questions", matchedQuestions);
                                            groupedArray.put(groupObj);
                                        }
                                    }
                                }

                                // 3. Vykreslíme zoznam tvojím pôvodným StatusListAdapter!
                                LinearLayoutManager manager = new LinearLayoutManager(ShowStatusActivity.this);
                                manager.setOrientation(LinearLayoutManager.VERTICAL);
                                rv_status.setLayoutManager(manager);

                                StatusListAdapter userListAdapter = new StatusListAdapter(ShowStatusActivity.this, groupedArray);
                                rv_status.setAdapter(userListAdapter);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        })
                        .addOnFailureListener(e -> {
                            rl_Loader.setVisibility(View.GONE);
                            Log.e("ShowStatusActivity", "Failed to fetch categories", e);
                        });
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(ShowStatusActivity.this, v, errorMessage);
            }
        });
    }


    // --- INTERNÝ ADAPTÉR PRE ZOBRAZENIE ZÁUJMOV ---
  /*  private class SelectedInterestsAdapter extends RecyclerView.Adapter<SelectedInterestsAdapter.ViewHolder> {
        private List<String> list;

        public SelectedInterestsAdapter(List<String> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.text_item, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            // Zobrazíme indexované záujmy z Firestore v angličtine
            holder.txt_name.setText((position + 1) + ". " + list.get(position));

            // Skryjeme prepínač pre zobrazenie
            View switchView = holder.itemView.findViewById(R.id.switch_interest);
            if (switchView != null) switchView.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txt_name;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txt_name = itemView.findViewById(R.id.txt_name);
            }
        }
    }*/
}
