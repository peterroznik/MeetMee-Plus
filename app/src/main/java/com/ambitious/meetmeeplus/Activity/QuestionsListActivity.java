package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.Adapter.QuestionListAdapter;
import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.QuestionResponse;
import com.ambitious.meetmeeplus.Result.QuestionResult;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuestionsListActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private RecyclerView rv_questions;
    private RelativeLayout rl_Loader;
    private String user_id, category_id, sub_category_id, type;
    private QuestionResponse questionResponse;
    private QuestionListAdapter questionListAdapter;
    private AppCompatButton submit_btn;
    private List<QuestionResult> questionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questions_list);
        findId();
        user_id = getData(this, "user_id", "");
        category_id = getIntent().getExtras().getString("category_id");
        sub_category_id = getIntent().getExtras().getString("sub_category_id");
        type = getIntent().getExtras().getString("type");
        getQuestionsCall(back_btn);
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        rv_questions = findViewById(R.id.rv_questions);
        rl_Loader = findViewById(R.id.rl_Loader);
        submit_btn = findViewById(R.id.submit_btn);

        back_btn.setOnClickListener(this);
        submit_btn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == submit_btn) {
//            if (type.equalsIgnoreCase("new")){
//                Intent intent = new Intent(getApplicationContext(), HomeActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                startActivity(intent);
//                finish();
//            }else {
//                finish();
//            }
            finish();
        }
    }

    private void getQuestionsCall(final View v) {
        rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_questions(user_id, category_id, sub_category_id);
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
                            questionResponse = gson.fromJson(responseData, QuestionResponse.class);
                            questionList = questionResponse.getResult();
                            LinearLayoutManager manager = new LinearLayoutManager(QuestionsListActivity.this);
                            manager.setOrientation(LinearLayoutManager.VERTICAL);
                            rv_questions.setLayoutManager(manager);
                            questionListAdapter = new QuestionListAdapter(QuestionsListActivity.this, questionList, new QuestionListAdapter.onclickEvent() {
                                @Override
                                public void addToCart(int poss, AppCompatCheckBox checkBox) {
                                    if (questionList.get(poss).getType().equalsIgnoreCase("Basic")) {
                                        updateQuestionCall(v, questionList.get(poss).getQuestionId(), checkBox, poss);
                                    } else {
                                        getProfileCall(v, questionList.get(poss).getQuestionId(), checkBox, poss);
                                    }
                                }
                            });
                            rv_questions.setAdapter(questionListAdapter);
                        } else {
                            CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.str_fail));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void updateQuestionCall(final View v, String question_id, AppCompatCheckBox checkBox, int poss) {
        //rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().update_user_question(user_id, question_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            if (questionList.get(poss).getIsSelected().equalsIgnoreCase("1")) {
                                questionList.get(poss).setIsSelected("0");
                            } else {
                                questionList.get(poss).setIsSelected("1");
                            }
                            questionListAdapter.notifyDataSetChanged();
                        } else {
                            checkBox.setChecked(false);
                            CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, "" + object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void getProfileCall(final View v, String question_id, AppCompatCheckBox checkBox, int poss) {
        //rl_Loader.setVisibility(View.VISIBLE);
        Call<ResponseBody> call = AppConfig.loadInterface().get_profile(user_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            if (!object.getString("plan_id").equalsIgnoreCase("1")){
                                updateQuestionCall(v, questionList.get(poss).getQuestionId(), checkBox, poss);
                            }else {
                                checkBox.setChecked(false);
                                CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, "Please subscribe for premium statuses");
                            }
                        } else {
                            CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, "" + object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(QuestionsListActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

}