package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.R;

import org.json.JSONArray;
import org.json.JSONObject;


public class StatusListAdapter extends RecyclerView.Adapter<StatusListAdapter.MyViewHolder> {

    private Activity context;
    private JSONArray array;

    public StatusListAdapter(Activity context, JSONArray array) {
        this.context = context;
        this.array = array;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.status_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        try {
            JSONObject object = array.getJSONObject(i);
            myViewHolder.txt_catname.setText(object.getString("category_name"));
            String question = "";
            JSONArray questions = object.getJSONArray("questions");
            for (int x = 0; x < questions.length(); x++) {
                if (question.equalsIgnoreCase("")) {
                    question = (x + 1) + "." + questions.getJSONObject(x).getString("question_name");
                } else {
                    question = question + "\n" + (x + 1) + "." + questions.getJSONObject(x).getString("question_name");
                }
            }
            myViewHolder.txt_question.setText(question);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int getItemCount() {
        return array.length();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView txt_catname, txt_question;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            txt_catname = itemView.findViewById(R.id.txt_catname);
            txt_question = itemView.findViewById(R.id.txt_question);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });

        }
    }

}
