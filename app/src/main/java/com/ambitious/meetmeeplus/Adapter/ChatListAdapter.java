package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.ChatActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.ConversationResult;
import com.bumptech.glide.Glide;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.MyViewHolder> {

    private Activity context;
    private List<ConversationResult> result;

    public ChatListAdapter(Activity context, List<ConversationResult> result) {
        this.context = context;
        this.result = result;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.chat_list_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int i) {
        try {
            myViewHolder.txt_name.setText(result.get(i).getSenderName());
            myViewHolder.txt_message.setText(result.get(i).getLastMessage());
            myViewHolder.txt_time.setText(result.get(i).getTimeAgo());

            Glide.with(context)
                    .load(result.get(i).getSenderImage())
                    .centerCrop()
                    .placeholder(R.drawable.logo_1)
                    .into(myViewHolder.profile_image);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public int getItemCount() {
        return result.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView profile_image;
        AppCompatTextView txt_name, txt_message, txt_time;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profile_image = itemView.findViewById(R.id.profile_image);
            txt_name = itemView.findViewById(R.id.txt_name);
            txt_message = itemView.findViewById(R.id.txt_message);
            txt_time = itemView.findViewById(R.id.txt_time);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, ChatActivity.class);
                    intent.putExtra("receiver_id", result.get(getAdapterPosition()).getSenderId());
                    intent.putExtra("name", result.get(getAdapterPosition()).getSenderName());
                    context.startActivity(intent);
                }
            });

        }
    }
}
