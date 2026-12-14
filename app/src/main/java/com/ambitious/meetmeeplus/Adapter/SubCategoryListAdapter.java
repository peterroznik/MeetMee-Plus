package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.QuestionsListActivity;
import com.ambitious.meetmeeplus.R;

import java.util.List;

public class SubCategoryListAdapter extends RecyclerView.Adapter<SubCategoryListAdapter.MyViewHolder> {

    private Activity context;
    private String categoryId; // Pridané pre prenos kategórie
    private List<String> result; // Prerobené na čistý List<String>

    // Upravený konštruktor
    public SubCategoryListAdapter(Activity context, String categoryId, List<String> result) {
        this.context = context;
        this.categoryId = categoryId;
        this.result = result;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.text_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        // Nastavíme priamo text z Firestore
        myViewHolder.txt_name.setText(result.get(i));
    }

    @Override
    public int getItemCount() {
        return result.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView txt_name;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_name = itemView.findViewById(R.id.txt_name);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, QuestionsListActivity.class);
                    // Odovzdáme ID kategórie a názov podkategórie
                    intent.putExtra("category_id", categoryId);
                    intent.putExtra("sub_category_id", result.get(getAdapterPosition()));
                    context.startActivity(intent);
                }
            });
        }
    }
}
