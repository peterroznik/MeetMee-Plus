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
import com.ambitious.meetmeeplus.Activity.SubCategoryListActivity; // <--- TENTO IMPORT TU CHÝBA!
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.CategoryResult;

import java.util.List;


public class CategoryListAdapter extends RecyclerView.Adapter<CategoryListAdapter.MyViewHolder> {

    private Activity context;
    private List<CategoryResult> result;
    private String type;

    public CategoryListAdapter(Activity context, List<CategoryResult> result, String type) {
        this.context = context;
        this.result = result;
        this.type = type;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.text_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        myViewHolder.txt_name.setText(result.get(i).getCategoryName());

        // Pridaj na koniec metódy onBindViewHolder() v CategoryListAdapter.java:
        View switchView = myViewHolder.itemView.findViewById(R.id.switch_interest);
        if (switchView != null) {
            switchView.setVisibility(View.GONE); // Skryje okrúhly prepínač pre Dating a Hobbies!
        }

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
                    int pos = getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    // --- OPRAVENÉ: Otvoríme našu novú, plne funkčnú SubCategoryListActivity ---
                    Intent intent = new Intent(context, SubCategoryListActivity.class);
                    intent.putExtra("category_id", result.get(pos).getCategoryId());
                    intent.putExtra("type", type);
                    context.startActivity(intent);
                }
            });
        }
    }


}
