package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.App.MySharedPref;
import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SubCategoryListAdapter extends RecyclerView.Adapter<SubCategoryListAdapter.MyViewHolder> {

    private Activity context;
    private String categoryId;
    private List<String> result;
    private String userId;
    private List<String> selectedInterests = new ArrayList<>(); // Globálne pole pre záujmy

    public SubCategoryListAdapter(Activity context, String categoryId, List<String> result) {
        this.context = context;
        this.categoryId = categoryId;
        this.result = result;
        // Načítame ID prihláseného používateľa
        this.userId = MySharedPref.getData(context, "user_id", "1797203513177");
        loadSelectedInterests(); // Načítame aktuálne záujmy z Firestore
    }

    // BEZPEČNÉ načítanie záujmov s null poistkou
    private void loadSelectedInterests() {
        FirebaseFirestore.getInstance().collection("users").document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("interests")) {
                        List<String> list = (List<String>) doc.get("interests");
                        if (list != null) {
                            selectedInterests = list;
                        } else {
                            selectedInterests = new ArrayList<>();
                        }
                        notifyDataSetChanged(); // Prekreslí prepínače podľa databázy!
                    }
                });
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.text_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        String interestName = result.get(i);
        myViewHolder.txt_name.setText(interestName);

        // Nastavíme prepínač podľa toho, či ho má používateľ v databáze vybraný [1]
        myViewHolder.switch_interest.setChecked(selectedInterests.contains(interestName));
    }

    @Override
    public int getItemCount() {
        return result.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView txt_name;
        android.widget.CompoundButton switch_interest; // Naša univerzálna materská trieda prepínačov

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_name = itemView.findViewById(R.id.txt_name);
            switch_interest = itemView.findViewById(R.id.switch_interest);

            // Kliknutie na riadok plynule prepne stav a uloží ho do Firestore
            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                String interestName = result.get(pos);
                boolean isCurrentlySelected = selectedInterests.contains(interestName);

                // 1. Vizuálne prepneme stav
                switch_interest.setChecked(!isCurrentlySelected);

                // 2. Zapíšeme zmenu do Firestore (v reálnom čase)
                if (!isCurrentlySelected) {
                    selectedInterests.add(interestName);
                    FirebaseFirestore.getInstance().collection("users").document(userId)
                            .update("interests", FieldValue.arrayUnion(interestName))
                            .addOnSuccessListener(aVoid -> Log.d("Firestore", "Záujem pridaný"));
                } else {
                    selectedInterests.remove(interestName);
                    FirebaseFirestore.getInstance().collection("users").document(userId)
                            .update("interests", FieldValue.arrayRemove(interestName))
                            .addOnSuccessListener(aVoid -> Log.d("Firestore", "Záujem odobraný"));
                }
            });
        }
    }
}
