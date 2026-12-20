package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.UserListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.UsersResponse;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_user;
    private String user_id;
    private RelativeLayout rl_Loader;
    private Double latitude, longitude;
    private int distance;

    private DocumentSnapshot lastVisibleDocument = null;

    private boolean isLastPageReached = false;

    private boolean isLoading = false;

    private java.util.List<com.ambitious.meetmeeplus.Result.UsersResult> totalUserList = new java.util.ArrayList<>();

    private UserListAdapter userListAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);
        /*  --- prevzatie dizajnu z hlavneho okna je teraz v themes.xml
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(android.graphics.Color.parseColor("#1d4ed8"));
        }*/

        findId();
        user_id = getData(this, "user_id", "");
        distance= Integer.parseInt(getIntent().getExtras().getString("distance"));
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            getUsersCall(rv_user);
        }
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_user = findViewById(R.id.rv_user);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }
    }

    private void getUsersCall(final View v) {

        if (isLoading || isLastPageReached) return;

        isLoading = true;

        //rl_Loader.setVisibility(View.VISIBLE);


        com.ambitious.meetmeeplus.App.FirestoreHelper.getUsersListPaginated(user_id, lastVisibleDocument, 15,

                new com.ambitious.meetmeeplus.App.FirestoreHelper.PaginatedCallback<java.util.List<com.ambitious.meetmeeplus.Result.UsersResult>>() {

                    @Override

                    public void onSuccess(java.util.List<com.ambitious.meetmeeplus.Result.UsersResult> resultList, DocumentSnapshot lastDocument) {

                        rl_Loader.setVisibility(View.GONE);

                        isLoading = false;

                        if (resultList.size() < 15) isLastPageReached = true;

                        lastVisibleDocument = lastDocument;


                        if (userListAdapter == null) {

                            totalUserList.addAll(resultList);

                            LinearLayoutManager manager = new LinearLayoutManager(UserListActivity.this);

                            rv_user.setLayoutManager(manager);

                            userListAdapter = new UserListAdapter(UserListActivity.this, totalUserList);

                            rv_user.setAdapter(userListAdapter);



                            // Detekcia rolovania na spodok

                            rv_user.addOnScrollListener(new RecyclerView.OnScrollListener() {

                                @Override

                                public void onScrolled(RecyclerView r, int dx, int dy) {

                                    if (dy > 0 && (manager.getChildCount() + manager.findFirstVisibleItemPosition()) >= manager.getItemCount()) {

                                        getUsersCall(v);

                                    }

                                }

                            });

                        } else {

                            totalUserList.addAll(resultList);

                            userListAdapter.notifyDataSetChanged();

                        }

                    }


                    @Override

                    public void onFailure(String errorMessage) {

                        rl_Loader.setVisibility(View.GONE);

                        isLoading = false;

                        CustomSnakbar.showErrorSnakabar(UserListActivity.this, v, errorMessage);

                    }

                });

    }


}