package com.ambitious.meetmeeplus.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.ChatActivity;
import com.ambitious.meetmeeplus.Activity.MatchProfileActivity;
import com.ambitious.meetmeeplus.Activity.ViewProfileActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;

import java.util.List;

//import de.hdodenhof.circleimageview.CircleImageView;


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
        UsersResult user = list.get(i);

        // Načítame meno a ďalšie údaje do textových polí...
        myViewHolder.txt_uname.setText(user.getName());

        // 1. NAČÍTAME ZVOLENÝ ŠTÝL Z SHAREDPREFERENCES
        String style = com.ambitious.meetmeeplus.App.MySharedPref.getData(context, "marker_style", "edge");

        // 2. DYNAMICKÉ NAČÍTANIE FOTKY CEZ GLIDE PODĽA TÉMY
        if (style.equalsIgnoreCase("edge")) {
            // A) HRANATÝ ŠTÝL (Zobrazí fotku ako pekný vycentrovaný štvorec)
            Glide.with(context)
                    .load(user.getUserImage())
                    .placeholder(R.drawable.logo_1)
                    .centerCrop() // <--- Dokonalý štvorcový orez
                    .into(myViewHolder.profile_image);
        } else {
            // B) OKRÚHLY ŠTÝL (Glide sám asynchrónne oreže fotku do dokonalého kruhu!)
            Glide.with(context)
                    .load(user.getUserImage())
                    .placeholder(R.drawable.logo_1)
                    .circleCrop() // <--- MAGICKÝ RIADOK PRE AUTOMATICKÝ KRUH
                    .into(myViewHolder.profile_image);
        }
    }



    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView profile_image;
        TextView txt_uname;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            profile_image = (ImageView) itemView.findViewById(R.id.profile_image);

            txt_uname = itemView.findViewById(R.id.txt_uname);

// Prepíš onClick v RecentChatListAdapter.java:
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int pos = getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    UsersResult user = list.get(pos); // Používateľ z histórie
                    final String parentId = user.getUserId();
                    final String userName = user.getName();

                    String[] options = {"Zobraziť profil", "Spustiť čet"};
                    androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
                    builder.setTitle("Čo chcete urobiť s " + userName + "?");
                    builder.setItems(options, new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            if (which == 0) {

                                Intent intent = new Intent(context, ViewProfileActivity.class);

                                intent.putExtra("user_id", parentId);

                                context.startActivity(intent);

                            } else if (which == 1) {
                                // 2. Spustiť čet
                                Intent intent = new Intent(context, ChatActivity.class);
                                intent.putExtra("receiver_id", parentId);
                                intent.putExtra("name", userName);
                                context.startActivity(intent);
                            }
                        }
                    });
                    builder.show();
                }
            });


        }
    }
}
