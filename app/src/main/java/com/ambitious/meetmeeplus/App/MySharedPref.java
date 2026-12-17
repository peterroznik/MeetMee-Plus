package com.ambitious.meetmeeplus.App;

import android.content.Context;
import android.content.SharedPreferences;

public class MySharedPref {

    public static SharedPreferences sp;


    public static void saveData(Context context, String key, String value) {
        sp = context.getSharedPreferences("meetmee_pluse", context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public static String getData(Context context, String key, String value) {
        try {
            sp = context.getSharedPreferences("meetmee_pluse", context.MODE_PRIVATE);
            return sp.getString(key, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void DeleteData(Context context) {
        sp = context.getSharedPreferences("meetmee_pluse", context.MODE_PRIVATE);
        sp.edit().clear().commit();
    }

    public static void NullData(Context context, String key) {
        sp = context.getSharedPreferences("meetmee_pluse", context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(key, null);
        editor.commit();
    }


}
