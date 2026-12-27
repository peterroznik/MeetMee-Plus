package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import com.ambitious.meetmeeplus.App.FirestoreHelper;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.R;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class MatchProfileActivity extends AppCompatActivity implements View.OnClickListener {

    // OPRAVENÉ: view_profile_text sme odobrali z TextViews...
    private AppCompatTextView skip_tv, tv_congratulation, details_tv2;

    // ...a presunuli sme ho sem pod AppCompatButton, aby presne sedel s naším XML!
    private AppCompatButton Send_message_btn, match_btn, view_profile_text;

    private RelativeLayout rl_Loader, lay_main;
    private String user_id, user_name, parent_id;
    private CircleImageView match_partner_image, user_profile_image1;

    private android.speech.tts.TextToSpeech tts;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_profile);
        findId();
        user_id = getData(this, "user_id", "");
        parent_id = getIntent().getExtras().getString("parent_id");
        getMatchCall(match_btn);
    }

    private void findId() {
        skip_tv = findViewById(R.id.skip_tv);
        Send_message_btn = findViewById(R.id.Send_message_btn);

        // Prepojenie na tlačidlo z nášho nového XML (btn_view_profile)
        view_profile_text = findViewById(R.id.btn_view_profile);

        rl_Loader = findViewById(R.id.rl_Loader);
        lay_main = findViewById(R.id.lay_main);
        match_btn = findViewById(R.id.match_btn);
        match_partner_image = findViewById(R.id.match_partner_image);
        user_profile_image1 = findViewById(R.id.user_profile_image1);
        tv_congratulation = findViewById(R.id.tv_congratulation);
        details_tv2 = findViewById(R.id.details_tv2);

        // Bezpečné nastavenie klikacích poslucháčov
        if (skip_tv != null) skip_tv.setOnClickListener(this);
        if (Send_message_btn != null) Send_message_btn.setOnClickListener(this);
        if (view_profile_text != null) view_profile_text.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == skip_tv) {
            finish();
        } else if (view == Send_message_btn) {
            Intent intent = new Intent(MatchProfileActivity.this, ChatActivity.class);
            intent.putExtra("receiver_id", parent_id);
            intent.putExtra("name", user_name);
            startActivity(intent);
        } else if (view == view_profile_text) {
            startActivity(new Intent(getApplicationContext(), ViewProfileActivity.class).putExtra("user_id", parent_id));
        }
    }

    private void getMatchCall(final View v) {


        FirestoreHelper.getUserProfile(user_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
            @Override
            public void onSuccess(JSONObject myProfile) {
                FirestoreHelper.getUserProfile(parent_id, new FirestoreHelper.FirestoreCallback<JSONObject>() {
                    @Override
                    public void onSuccess(JSONObject partnerProfile) {
                        //rl_Loader.setVisibility(View.GONE);
                        lay_main.setVisibility(View.VISIBLE);

                        try {
                            String myImage = myProfile.optString("user_image", "");
                            String partnerImage = partnerProfile.optString("user_image", "");
                            user_name = partnerProfile.optString("name", "Užívateľ");

                            Glide.with(MatchProfileActivity.this)
                                    .load(myImage != null && !myImage.isEmpty() ? myImage : R.drawable.logo_1)
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(user_profile_image1);

                            Glide.with(MatchProfileActivity.this)
                                    .load(partnerImage != null && !partnerImage.isEmpty() ? partnerImage : R.drawable.logo_1)
                                    .placeholder(R.drawable.ic_camera_3)
                                    .into(match_partner_image);

                            List<String> myInterests = new ArrayList<>();
                            if (myProfile.has("interests")) {
                                JSONArray arr = myProfile.getJSONArray("interests");
                                for (int i = 0; i < arr.length(); i++) myInterests.add(arr.getString(i));
                            }

                            List<String> partnerInterests = new ArrayList<>();
                            if (partnerProfile.has("interests")) {
                                JSONArray arr = partnerProfile.getJSONArray("interests");
                                for (int i = 0; i < arr.length(); i++) partnerInterests.add(arr.getString(i));
                            }

                            int percent = calculateMatchPercentage(myInterests, partnerInterests);

                            if (percent == 0) {
                                tv_congratulation.setText(getResources().getString(R.string.str_oppss));
                                details_tv2.setText(getResources().getString(R.string.not_matched));
                            } else {
                                tv_congratulation.setText(getResources().getString(R.string.congratulations));
                                details_tv2.setText(getResources().getString(R.string.do_not_waste_time_and_start_a_conversation_with_each_other_hurry_up));

                                // 🛠️ OPRAVA: Prečítanie gratulácie nahlas v angličtine! [1.1.2]

                                //speakText("Congratulations! You share " + percent + " percent of mutual interests with " + user_name);  //  speakText  : txttospeech

                                speakText("Congratulations! You share " + percent + " percent of mutual interests!");




                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        rl_Loader.setVisibility(View.GONE);
                        CustomSnakbar.showErrorSnakabar(MatchProfileActivity.this, v, errorMessage);
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showErrorSnakabar(MatchProfileActivity.this, v, errorMessage);
            }
        });
    }

    private int calculateMatchPercentage(List<String> myInterests, List<String> otherInterests) {
        if (myInterests == null || otherInterests == null || myInterests.isEmpty() || otherInterests.isEmpty()) {
            return 0;
        }

        int sharedCount = 0;
        for (String interest : myInterests) {
            if (otherInterests.contains(interest)) {
                sharedCount++;
            }
        }

        // Kľúčový fix: Delíme veľkosťou väčšieho zoznamu namiesto jednostranného
        int maxSize = Math.max(myInterests.size(), otherInterests.size());
        return (sharedCount * 100) / maxSize;
    }

    private void speakText(String text) {

        // 🛠️ KĽÚČOVÝ FIX: Spustíme inicializáciu na hlavnom vlákne (UI Thread) [1.1]

        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {

            if (tts != null) {

                tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

            } else {

                tts = new android.speech.tts.TextToSpeech(getApplicationContext(), status -> {

                    if (status == android.speech.tts.TextToSpeech.SUCCESS) {

                        tts.setLanguage(Locale.US);

                        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "MeetMeeTTS");

                    }

                });

            }

        });

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Uvoľnenie pamäte Text-to-Speech
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }


}
