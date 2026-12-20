package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.ambitious.meetmeeplus.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class WebViewActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView img_back;
    private TextView txt_name;
    private WebView myWeb;
    private String name;
    private RelativeLayout rl_Loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        findId();

        name = getIntent().getExtras().getString("name");
        txt_name.setText(name);

        //rl_Loader.setVisibility(View.VISIBLE);

        // 1. URČÍME ID DOKUMENTU PODĽA NÁZVU (Prepojenie na Firestore) [1]
        // 1. Prečítame ID stránky priamo z Intentu [1]

        String documentId = getIntent().getExtras().getString("page_id", "about_us");
        // 2. Zistíme aktuálne nastavený jazyk aplikácie (napr. "sk", "en", "cs") [1]

        String lang = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();

        if (lang.isEmpty()) lang = "en";

        final String finalLang = lang;



        if (name.toLowerCase().contains("term")) {
            documentId = "terms";
        } else if (name.toLowerCase().contains("privacy")) {
            documentId = "privacy";
        }

// 3. Stiahneme dáta z Firestore

        FirebaseFirestore.getInstance().collection("pages").document(documentId)

                .get()

                .addOnSuccessListener(documentSnapshot -> {

                    rl_Loader.setVisibility(View.GONE);

                    if (documentSnapshot.exists()) {

                        // Načítame preložené polia (napr. title_sk a content_sk)

                        String title = documentSnapshot.getString("title_" + finalLang);

                        String content = documentSnapshot.getString("content_" + finalLang);


                        // Poistka: Ak preklad v DB chýba, použijeme angličtinu

                        if (title == null || title.isEmpty()) {

                            title = documentSnapshot.getString("title_en");

                            content = documentSnapshot.getString("content_en");

                        }


                        String htmlContent = "<html><head><style>" +

                                "body { font-family: 'Helvetica Neue', Arial, sans-serif; padding: 15px; color: #333333; line-height: 1.6; font-size: 15px; }" +

                                "h2 { color: #1d4ed8; font-size: 20px; border-bottom: 1px solid #eeeeee; padding-bottom: 8px; }" +

                                "</style></head><body>" +

                                "<h2>" + title + "</h2>" +

                                "<p>" + content + "</p>" +

                                "</body></html>";


                        myWeb.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);

                    } else {

                        Toast.makeText(WebViewActivity.this, "Page not found!", Toast.LENGTH_LONG).show();

                    }

                })

                .addOnFailureListener(e -> {

                    rl_Loader.setVisibility(View.GONE);

                    Toast.makeText(WebViewActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                });

    }

    private void findId() {
        myWeb = findViewById(R.id.myWeb);
        img_back = findViewById(R.id.img_back);
        txt_name = findViewById(R.id.txt_name);
        rl_Loader = findViewById(R.id.rl_Loader);

        img_back.setOnClickListener(this);
    }

    @Override
    public void onBackPressed() {
        if (myWeb != null && myWeb.canGoBack()) {
            myWeb.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == img_back) {
            finish();
        }
    }
}
