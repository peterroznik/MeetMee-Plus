package com.ambitious.meetmeeplus.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.R;
public class WebViewActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView img_back;
    private TextView txt_name;
    private WebView myWeb;
    private String name, url = "";
    private RelativeLayout rl_Loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        findId();
        name = getIntent().getExtras().getString("name");
        url = getIntent().getExtras().getString("url");
        Log.e("Url:-", "" + url);
        rl_Loader.setVisibility(View.VISIBLE);
        txt_name.setText(name);
        myWeb.setWebViewClient(new AppWebViewClients());
        myWeb.getSettings().setJavaScriptEnabled(true);
        // Clear all the Application Cache, Web SQL Database and the HTML5 Web Storage
        WebStorage.getInstance().deleteAllData();
        myWeb.clearCache(true);
        myWeb.clearFormData();
        myWeb.clearHistory();
        myWeb.clearSslPreferences();
        myWeb.loadUrl(url);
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
        if (myWeb != null) {
            if (myWeb.canGoBack()) {
                myWeb.goBack();
            } else {
                super.onBackPressed();
            }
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

    public class AppWebViewClients extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // TODO Auto-generated method stub
            view.loadUrl(url);
            return true;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            // TODO Auto-generated method stub
            super.onPageFinished(view, url);
            rl_Loader.setVisibility(View.GONE);
        }
    }

}