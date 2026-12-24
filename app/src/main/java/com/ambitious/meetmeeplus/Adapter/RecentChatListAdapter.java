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
import com.ambitious.meetmeeplus.Activity.ViewProfileActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.Locale;

public class RecentChatListAdapter extends RecyclerView.Adapter<RecentChatListAdapter.MyViewHolder> {
    private Activity context;
    private List<UsersResult> list;
    private Double myLat, myLng;


    public RecentChatListAdapter(Activity context, List<UsersResult> list, Double myLat, Double myLng) {
        this.context = context;
        this.list = list;
        this.myLat = myLat;
        this.myLng = myLng;
    }

    @NonNull @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup vg, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.recent_chat_list_item, vg, false);
        return new MyViewHolder(mView);
    }


    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
        try { // POISTKA: Try-catch na celú metódu zabráni akémukoľvek pádu aplikácie
            UsersResult user = list.get(i);
            if (user == null) return;

            // Predvolené hodnoty
            if (holder.txt_name != null) holder.txt_name.setText(user.getName());
            if (holder.txt_uname != null) holder.txt_uname.setText(user.getName());
            if (holder.txt_distance != null) holder.txt_distance.setText("Distance: Unknown");
            if (holder.txt_status != null) holder.txt_status.setText("Status: Offline");

            String partnerId = user.getUserId();
            if (partnerId != null && !partnerId.isEmpty()) {
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(partnerId)
                        .get()
                        .addOnSuccessListener(doc -> {
                            if (doc.exists()) {
                                String realUsername = doc.getString("username");
                                String realCity = doc.getString("city");
                                Boolean isOnline = doc.getBoolean("is_online");

                                if (realUsername != null && holder.txt_uname != null) {
                                    holder.txt_uname.setText(realUsername);
                                }
                                if (holder.txt_city != null) {
                                    holder.txt_city.setText(realCity != null ? "City: " + realCity : "City: Unknown");
                                }

                                // 1. GEOLOKÁCIA: Uprednostnenie živého GeoPoint pred starými String/Double lat/lng poliami
                                double partnerLat = 0.0;
                                double partnerLng = 0.0;

                                com.google.firebase.firestore.GeoPoint publicLoc = doc.getGeoPoint("public_location");
                                if (publicLoc != null) {
                                    partnerLat = publicLoc.getLatitude();
                                    partnerLng = publicLoc.getLongitude();
                                } else {
                                    Object latObj = doc.get("lat");
                                    Object lngObj = doc.get("lng");
                                    if (latObj != null && lngObj != null) {
                                        try {
                                            partnerLat = Double.parseDouble(String.valueOf(latObj));
                                            partnerLng = Double.parseDouble(String.valueOf(lngObj));
                                        } catch (Exception ignored) {}
                                    }
                                }

                                // 2. DYNAMICKÝ VÝPOČET VZDIALENOSTI (s poistkou proti Nulovému ostrovu)
                                if (partnerLat != 0.0 && partnerLng != 0.0
                                        && myLat != null && myLng != null && myLat != 0.0 && myLng != 0.0) {
                                    try {
                                        float[] results = new float[1];
                                        android.location.Location.distanceBetween(myLat, myLng, partnerLat, partnerLng, results);
                                        float distanceInMeters = results[0];

                                        if (holder.txt_distance != null) {
                                            if (distanceInMeters < 1000) {
                                                // Ak je vzdialenosť pod 1 km, zobrazíme ju v metroch (napr. 30m)
                                                holder.txt_distance.setText(String.format(Locale.US, "Distance: %.0fm", distanceInMeters));
                                            } else {
                                                holder.txt_distance.setText(String.format(Locale.US, "Distance: %.1f km", distanceInMeters / 1000f));
                                            }
                                        }
                                    } catch (Exception ignored) {}
                                } else {
                                    if (holder.txt_distance != null) {
                                        holder.txt_distance.setText("Distance: Unknown");
                                    }
                                }

                                // Status
                                if (holder.txt_status != null) {
                                    if (isOnline != null && isOnline) {
                                        holder.txt_status.setText("Status: Active");
                                        holder.txt_status.setTextColor(0xFF4CAF50);
                                    } else {
                                        holder.txt_status.setText("Status: Offline");
                                        holder.txt_status.setTextColor(0xFF757575);
                                    }
                                }
                            }
                        }).addOnFailureListener(e -> android.util.Log.e("MEETMEE", "Chyba: " + e.getMessage()));
            }

            // DÁTUM: Oprava formátu na dd.MM.yy HH:mm s poistkou na sekundy/milisekundy
            if (holder.txt_date != null) {
                long ts = user.getTimestamp();
                if (ts != 0) {
                    // Poistka: Ak je timestamp vo Firestore uložený v sekundách, vynásobíme ho 1000 na milisekundy
                    if (ts < 100000000000L) {
                        ts = ts * 1000;
                    }
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yy HH:mm", Locale.getDefault());
                    holder.txt_date.setText("Date: " + sdf.format(new java.util.Date(ts)));
                } else {
                    // Ak je hodnota stále 0, pravdepodobne v databáze chýba pole "timestamp" alebo má nesprávny typ v UsersResult.java
                    holder.txt_date.setText("Date: None");
                }
            }

            // Glide fotka
            if (holder.profile_image != null) {
                String style = com.ambitious.meetmeeplus.App.MySharedPref.getData(context, "marker_style", "edge");
                if (style.equalsIgnoreCase("edge")) {
                    Glide.with(context).load(user.getUserImage()).placeholder(R.drawable.logo_1).centerCrop().into(holder.profile_image);
                } else {
                    Glide.with(context).load(user.getUserImage()).placeholder(R.drawable.logo_1).circleCrop().into(holder.profile_image);
                }
            }
        } catch (Exception e) {
            // Ak by nastala nečakaná chyba, zapíše sa do Logcatu, ale aplikácia nespadne!
            android.util.Log.e("RecentChatListAdapter", "Chyba v onBindViewHolder: " + e.getMessage());
        }
    }



    @Override public int getItemCount() { return list.size(); }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView profile_image;
        TextView txt_uname, txt_name, txt_distance, txt_city, txt_status, txt_date; // TU SÚ ZADEKLAROVANÉ POLIA

        public MyViewHolder(@NonNull View v) {
            super(v);
            profile_image = v.findViewById(R.id.profile_image);
            txt_uname = v.findViewById(R.id.txt_uname);
            txt_name = v.findViewById(R.id.txt_name); // TU SÚ PRIRADENÉ POLIA
            txt_distance = v.findViewById(R.id.txt_distance);
            txt_city = v.findViewById(R.id.txt_city);
            txt_status = v.findViewById(R.id.txt_status);
            txt_date = v.findViewById(R.id.txt_date);

            v.setOnClickListener(view -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                UsersResult user = list.get(pos);
                String[] options = {"Zobraziť profil", "Spustiť čet"};
                new androidx.appcompat.app.AlertDialog.Builder(context)
                        .setTitle("Čo chcete urobiť s " + user.getName() + "?")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                context.startActivity(new Intent(context, ViewProfileActivity.class).putExtra("user_id", user.getUserId()));
                            } else {
                                context.startActivity(new Intent(context, ChatActivity.class).putExtra("receiver_id", user.getUserId()).putExtra("name", user.getName()));
                            }
                        }).show();
            });
        }
    }

}
