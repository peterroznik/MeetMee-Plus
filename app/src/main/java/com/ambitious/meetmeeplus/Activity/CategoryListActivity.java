package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.CategoryListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.CategoryResponse;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_category;
    private RelativeLayout rl_Loader;
    private String type;
    private AppCompatButton submit_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_list);
        findId();
        type = getIntent().getExtras().getString("type");
        getCategoryCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_category = findViewById(R.id.rv_category);
        rl_Loader = findViewById(R.id.rl_Loader);
        submit_btn = findViewById(R.id.submit_btn);

        back_btn.setOnClickListener(this);
        submit_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        }else if (view==submit_btn){
            Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    private void getCategoryCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_category();
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        // System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Log.e("Get Category", "---->Success");
                            Gson gson = new Gson();
                            CategoryResponse categoryResponse = gson.fromJson(responseData, CategoryResponse.class);
                            LinearLayoutManager manager = new LinearLayoutManager(CategoryListActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            rv_category.setLayoutManager(manager);
                            CategoryListAdapter categoryListAdapter = new CategoryListAdapter(CategoryListActivity.this, categoryResponse.getResult(), type);
                            rv_category.setAdapter(categoryListAdapter);
                        } else {
                            CustomSnakbar.showSnakabar(CategoryListActivity.this, v, getString(R.string.str_fail));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(CategoryListActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(CategoryListActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}