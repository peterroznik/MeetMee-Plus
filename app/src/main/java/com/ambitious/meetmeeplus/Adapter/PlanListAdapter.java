package com.ambitious.meetmeeplus.Adapter;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.ambitious.meetmeeplus.Activity.PlanDetailActivity;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.SubscriptionResult;

import java.util.List;


public class PlanListAdapter extends RecyclerView.Adapter<PlanListAdapter.MyViewHolder> {

    private Activity context;
    private List<SubscriptionResult> result;

    public PlanListAdapter(Activity context, List<SubscriptionResult> result) {
        this.context = context;
        this.result = result;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View mView = LayoutInflater.from(context).inflate(R.layout.plan_list_item, viewGroup, false);
        return new MyViewHolder(mView);
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, int position) {

        if (position == 0) {
            holder.rv_lyt.setBackground(context.getResources().getDrawable(R.drawable.basic));
        } else if (position == 1) {
            holder.rv_lyt.setBackground(context.getResources().getDrawable(R.drawable.silver));
        } else if (position == 2) {
            holder.rv_lyt.setBackground(context.getResources().getDrawable(R.drawable.gold));
        } else if (position == 3) {
            holder.rv_lyt.setBackground(context.getResources().getDrawable(R.drawable.platinum));
        } else {
            holder.rv_lyt.setBackground(context.getResources().getDrawable(R.drawable.basic));
        }

        String lng = getData(context, "lng", "");
        if (lng.equalsIgnoreCase("en")) {
            holder.name_tv.setText(result.get(position).getPlanTitle());
            holder.coins_tv.setText("Get " + result.get(position).getPrice() + " Coins/month");
            holder.price_tv.setText("€" + result.get(position).getPrice() + "/Month");
            holder.description_tv.setText(result.get(position).getDescription());
        } else {
            holder.name_tv.setText(result.get(position).getPlanTitleSk());
            holder.coins_tv.setText("Get " + result.get(position).getPrice() + " Mince/mesiac");
            holder.price_tv.setText("€" + result.get(position).getPrice() + "/Mince");
            holder.description_tv.setText(result.get(position).getDescriptionSk());
        }

        holder.know_more_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.startActivity(new Intent(context, PlanDetailActivity.class).putExtra("plan_id",result.get(position).getPlanId()));
            }
        });

    }


    @Override
    public int getItemCount() {
        return result.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        private AppCompatTextView name_tv, coins_tv, price_tv, description_tv;
        private AppCompatButton know_more_btn;
        private LinearLayout rv_lyt;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            name_tv = itemView.findViewById(R.id.name_tv);
            coins_tv = itemView.findViewById(R.id.coins_tv);
            price_tv = itemView.findViewById(R.id.price_tv);
            description_tv = itemView.findViewById(R.id.description_tv);
            know_more_btn = itemView.findViewById(R.id.know_more_btn);
            rv_lyt = itemView.findViewById(R.id.rv_lyt);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    context.startActivity(new Intent(context, PlanDetailActivity.class).putExtra("plan_id",result.get(getAdapterPosition()).getPlanId()));
                }
            });

        }
    }
}
