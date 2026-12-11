package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.SubCategoryListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.SubCategoryResponse;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubCategoryListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_sub_category;
    private RelativeLayout rl_Loader;
    private String category_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_category_list);
        findId();
        category_id = getIntent().getExtras().getString("category_id");
        getSubCategoryCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_sub_category = findViewById(R.id.rv_sub_category);
        rl_Loader = findViewById(R.id.rl_Loader);

        back_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == back_btn) {
            finish();
        }
    }

    private void getSubCategoryCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_sub_category(category_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
//                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Gson gson = new Gson();
                            SubCategoryResponse subCategoryResponse = gson.fromJson(responseData, SubCategoryResponse.class);
                            LinearLayoutManager manager = new LinearLayoutManager(SubCategoryListActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            rv_sub_category.setLayoutManager(manager);
                            SubCategoryListAdapter categoryListAdapter = new SubCategoryListAdapter(SubCategoryListActivity.this, subCategoryResponse.getResult());
                            rv_sub_category.setAdapter(categoryListAdapter);
                        } else {
                            CustomSnakbar.showSnakabar(SubCategoryListActivity.this, v, getString(R.string.str_fail));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(SubCategoryListActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(SubCategoryListActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}