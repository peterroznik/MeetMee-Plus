package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.QuestionResult;

import java.util.List;


public class QuestionListAdapter extends RecyclerView.Adapter<QuestionListAdapter.MyViewHolder> {

    private Activity context;
    private List<QuestionResult> questions;
    private onclickEvent onclickEvent;

    public QuestionListAdapter(Activity context, List<QuestionResult> questions, onclickEvent onclickEvent) {
        this.context = context;
        this.questions = questions;
        this.onclickEvent = onclickEvent;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.question_list_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        try {
            myViewHolder.radio_button.setText(questions.get(i).getQuestionName());
            myViewHolder.txt_ttl.setText(questions.get(i).getType());
            if (questions.get(i).getType().equalsIgnoreCase("Basic")) {
                myViewHolder.txt_ttl.setTextColor(context.getResources().getColor(R.color.colorBlack));
                myViewHolder.radio_button.setTextColor(context.getResources().getColor(R.color.colorBlack));
            } else {
                myViewHolder.txt_ttl.setTextColor(context.getResources().getColor(R.color.colorBlue));
                myViewHolder.radio_button.setTextColor(context.getResources().getColor(R.color.colorBlue));
            }
            if (questions.get(i).getIsSelected().equalsIgnoreCase("1")) {
                myViewHolder.radio_button.setChecked(true);
            } else {
                myViewHolder.radio_button.setChecked(false);
            }
            myViewHolder.radio_button.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                    // myViewHolder.radio_button.setChecked(false);

                }
            });
            myViewHolder.radio_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onclickEvent.addToCart(i, myViewHolder.radio_button);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int getItemCount() {
        return questions.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        AppCompatCheckBox radio_button;
        TextView txt_ttl;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            radio_button = itemView.findViewById(R.id.radio_button);
            txt_ttl = itemView.findViewById(R.id.txt_ttl);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                }
            });

        }
    }

    public interface onclickEvent {
        void addToCart(int poss, AppCompatCheckBox radioButton);
    }
}
