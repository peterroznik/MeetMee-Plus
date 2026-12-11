package com.ambitious.meetmeeplus.App;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ambitious.meetmeeplus.R;
import com.google.android.material.snackbar.Snackbar;


public class CustomSnakbar {

    @SuppressLint("NewApi")
    public static void showSnakabar(Context context, View v, String msg) {
        try {
            Snackbar snackbar;
            snackbar = Snackbar.make(v, msg, Snackbar.LENGTH_SHORT);
            View snackBarView = snackbar.getView();
            snackBarView.setBackgroundColor(context.getResources().getColor(R.color.colorPrimaryDark));
            TextView textView = (TextView) snackBarView.findViewById(com.google.android.material.R.id.snackbar_text);
            textView.setTextColor(context.getResources().getColor(R.color.colorWhite));
            textView.setGravity(Gravity.CENTER);
            textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            snackbar.getView().getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
            snackbar.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("NewApi")
    public static void showErrorSnakabar(Context context, View v, String msg) {

        Snackbar snackbar;
        snackbar = Snackbar.make(v, msg, Snackbar.LENGTH_SHORT);
        View snackBarView = snackbar.getView();
        snackBarView.setBackgroundColor(context.getResources().getColor(R.color.colorRed));
        TextView textView = (TextView) snackBarView.findViewById(com.google.android.material.R.id.snackbar_text);
        textView.setTextColor(context.getResources().getColor(R.color.colorWhite));
        textView.setGravity(Gravity.CENTER);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        snackbar.getView().getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        snackbar.show();
    }


    @SuppressLint("NewApi")
    public static void showSuccessSnakabar(Context context, View v, String msg) {

        Snackbar snackbar;
        snackbar = Snackbar.make(v, msg, Snackbar.LENGTH_SHORT);
        View snackBarView = snackbar.getView();
        snackBarView.setBackgroundColor(context.getResources().getColor(R.color.colorGreen));
        TextView textView = (TextView) snackBarView.findViewById(com.google.android.material.R.id.snackbar_text);
        textView.setTextColor(context.getResources().getColor(R.color.colorWhite));
        textView.setGravity(Gravity.CENTER);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        snackbar.getView().getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        snackbar.show();
    }

}
