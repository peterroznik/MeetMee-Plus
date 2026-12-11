package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.MatchProfileActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.MyViewHolder> {

    private Activity context;
    private List<UsersResult> result;

    public UserListAdapter(Activity context, List<UsersResult> result) {
        this.context = context;
        this.result = result;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.user_list_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        try {
            Glide.with(context)
                    .load(result.get(i).getUserImage())
                    .placeholder(R.drawable.logo_1)
                    .into(myViewHolder.profile_image);
            myViewHolder.txt_name.setText(result.get(i).getName());
            myViewHolder.txt_distance.setText(result.get(i).getDistance() + " km");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int getItemCount() {
        return result.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        CircleImageView profile_image;
        AppCompatTextView txt_name, txt_distance;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profile_image = itemView.findViewById(R.id.profile_image);
            txt_name = itemView.findViewById(R.id.txt_name);
            txt_distance = itemView.findViewById(R.id.txt_distance);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, MatchProfileActivity.class).putExtra("parent_id", result.get(getAdapterPosition()).getUserId()));
                }
            });

        }
    }
}
