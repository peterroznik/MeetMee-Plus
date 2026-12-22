package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.RecentChatListAdapter;
import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;

import java.util.List;

public class HistoryActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private RecyclerView recent_rv, chats_rv;
    private RelativeLayout rl_Loader;
    private String user_id;
    private LinearLayout lay_not;
    private Double latitude = 0.0, longitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();

        // NOVÉ: Získanie GPS súradníc pre výpočet vzdialenosti v histórii
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
        }

        loadHistory();
        loadRecentMatches();
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        recent_rv = findViewById(R.id.recent_rv);
        chats_rv = findViewById(R.id.chats_rv);
        lay_not = findViewById(R.id.lay_not);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
        chats_rv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        recent_rv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }
    }

    private void loadHistory() {
        rl_Loader.setVisibility(View.VISIBLE);
        FirestoreHelper.getRecentConversations(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> activeChats) {
                rl_Loader.setVisibility(View.GONE);
                if (activeChats != null && !activeChats.isEmpty()) {
                    // ODOSIELAME SÚRADNICE DO ADAPTÉRA
                    RecentChatListAdapter adapter = new RecentChatListAdapter(HistoryActivity.this, activeChats, latitude, longitude);
                    chats_rv.setAdapter(adapter);
                    chats_rv.setVisibility(View.VISIBLE);
                    lay_not.setVisibility(View.GONE);
                } else {
                    chats_rv.setVisibility(View.GONE);
                    lay_not.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(HistoryActivity.this, chats_rv, "Chyba: " + errorMessage);
                lay_not.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadRecentMatches() {
        FirestoreHelper.getRecentMatches(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> result) {
                if (result != null && !result.isEmpty()) {
                    // ODOSIELAME SÚRADNICE DO ADAPTÉRA
                    RecentChatListAdapter adapter = new RecentChatListAdapter(HistoryActivity.this, result, latitude, longitude);
                    recent_rv.setAdapter(adapter);
                    recent_rv.setVisibility(View.VISIBLE);
                } else {
                    recent_rv.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("HistoryActivity", "Matches error: " + errorMessage);
            }
        });
    }
}
