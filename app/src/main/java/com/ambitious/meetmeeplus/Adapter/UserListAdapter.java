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
import java.util.Locale;
import de.hdodenhof.circleimageview.CircleImageView;

public class UserListAdapter extends RecyclerView.Adapter<UserListAdapter.MyViewHolder> {
    private Activity context;
    private List<UsersResult> result;
    private Double myLat, myLng;

    public UserListAdapter(Activity context, List<UsersResult> result, Double myLat, Double myLng) {
        this.context = context;
        this.result = result;
        this.myLat = myLat;
        this.myLng = myLng;
    }

    @NonNull @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup vg, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.user_list_item, vg, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
        try {
            UsersResult user = result.get(i);
            Glide.with(context).load(user.getUserImage()).placeholder(R.drawable.logo_1).into(holder.profile_image);
            holder.txt_username.setText(user.getUsername() != null ? user.getUsername() : "No Username");
            holder.txt_name.setText(user.getName());
            holder.txt_city.setText(user.getCity() != null ? "City: " + user.getCity() : "City: Unknown");

            // Výpočet reálnej vzdialenosti
            if (user.getLat() != null && user.getLng() != null && !user.getLat().isEmpty() && !user.getLng().isEmpty()) {
                float[] results = new float[1];
                android.location.Location.distanceBetween(myLat, myLng, Double.parseDouble(user.getLat()), Double.parseDouble(user.getLng()), results);
                holder.txt_distance.setText(String.format(Locale.US, "%.1f km", results[0] / 1000f));
            } else {
                holder.txt_distance.setText("Distance: Unknown");
            }

            // Online / Offline stav
            if (user.isOnline()) {
                holder.txt_status.setText("Status: Active");
                holder.txt_status.setTextColor(0xFF4CAF50); // Zelená
            } else {
                holder.txt_status.setText("Status: Offline");
                holder.txt_status.setTextColor(0xFF757575); // Sivá
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override public int getItemCount() { return result.size(); }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profile_image;
        TextView txt_username, txt_name, txt_distance, txt_city, txt_status;

        public MyViewHolder(@NonNull View v) {
            super(v);
            profile_image = v.findViewById(R.id.profile_image);
            txt_username = v.findViewById(R.id.txt_username);
            txt_name = v.findViewById(R.id.txt_name);
            txt_distance = v.findViewById(R.id.txt_distance);
            txt_city = v.findViewById(R.id.txt_city);
            txt_status = v.findViewById(R.id.txt_status);

            v.setOnClickListener(view -> context.startActivity(new Intent(context, MatchProfileActivity.class)
                    .putExtra("parent_id", result.get(getAdapterPosition()).getUserId())));
        }
    }
}
