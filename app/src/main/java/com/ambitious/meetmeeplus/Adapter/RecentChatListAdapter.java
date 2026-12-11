package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.MatchProfileActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


public class RecentChatListAdapter extends RecyclerView.Adapter<RecentChatListAdapter.MyViewHolder> {

    private Activity context;
    private List<UsersResult> list;

    public RecentChatListAdapter(Activity context, List<UsersResult> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.recent_chat_list_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        try {
            Glide.with(context)
                    .load(list.get(i).getUserImage())
                    .centerCrop()
                    .placeholder(R.drawable.logo_1)
                    .into(myViewHolder.profile_image);

            myViewHolder.txt_uname.setText("" + list.get(i).getUsername());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        CircleImageView profile_image;
        TextView txt_uname;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profile_image = itemView.findViewById(R.id.profile_image);
            txt_uname = itemView.findViewById(R.id.txt_uname);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, MatchProfileActivity.class).putExtra("parent_id", "" + list.get(getAdapterPosition()).getUserId()));
                }
            });

        }
    }
}
