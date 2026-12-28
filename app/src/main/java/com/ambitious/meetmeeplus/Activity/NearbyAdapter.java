// SÚBOR: app/src/main/java/com/ambitious/meetmeeplus/Activity/NearbyAdapter.java

package com.ambitious.meetmeeplus.Activity;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import java.util.List;

public class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(UsersResult user);
    }

    private List<UsersResult> userList;
    private OnItemClickListener listener;

    public NearbyAdapter(List<UsersResult> userList, OnItemClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    public void updateList(List<UsersResult> newList) {
        this.userList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_custom_marker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UsersResult user = userList.get(position);
        holder.txtName.setText(user.getName() + " (" + user.getAge() + ")");
        holder.txtDistance.setText(user.getDistance() + " km");

        Glide.with(holder.itemView.getContext())
                .load(user.getUserImage() != null && !user.getUserImage().isEmpty() ? user.getUserImage() : R.drawable.logo_1)
                .placeholder(R.drawable.logo_1)
                .into(holder.markImage);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(user));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView markImage;
        TextView txtName;
        TextView txtDistance;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            markImage = itemView.findViewById(R.id.markimage);
            txtName = itemView.findViewById(R.id.txt_name);
            txtDistance = itemView.findViewById(R.id.txt_distance);
        }
    }
}
