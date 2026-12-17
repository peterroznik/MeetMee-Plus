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
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.UsersResult;

import java.util.List;

public class HistoryActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton back_btn;
    private RecyclerView recent_rv, chats_rv;
    private RelativeLayout rl_Loader;
    private String user_id;
    private LinearLayout lay_not;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {

            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));

        }

        findId();
        user_id = getData(this, "user_id", "");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        recent_rv = findViewById(R.id.recent_rv);
        chats_rv = findViewById(R.id.chats_rv);
        lay_not = findViewById(R.id.lay_not);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }
    }

    private void loadHistory() {
        rl_Loader.setVisibility(View.VISIBLE);

        // Voláme našu novú metódu na vyhľadanie konverzácií
        FirestoreHelper.getRecentConversations(user_id, new FirestoreHelper.FirestoreCallback<List<UsersResult>>() {
            @Override
            public void onSuccess(List<UsersResult> activeChats) {
                rl_Loader.setVisibility(View.GONE);
                if (activeChats != null && !activeChats.isEmpty()) {
                    LinearLayoutManager manager = new LinearLayoutManager(HistoryActivity.this);
                    manager.setOrientation(LinearLayoutManager.VERTICAL); // Vertikálny zoznam konverzácií
                    chats_rv.setLayoutManager(manager);

                    // Nastavíme adaptér pre aktívne čety
                    RecentChatListAdapter adapter = new RecentChatListAdapter(HistoryActivity.this, activeChats);
                    chats_rv.setAdapter(adapter);

                    chats_rv.setVisibility(View.VISIBLE);
                    lay_not.setVisibility(View.GONE);
                } else {
                    chats_rv.setVisibility(View.GONE);
                    lay_not.setVisibility(View.VISIBLE); // Zobrazí "Žiadne správy"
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

}
