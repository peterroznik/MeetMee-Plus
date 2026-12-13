package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;
import static com.ambitious.meetmeeplus.App.MySharedPref.saveData;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.GPSTracker;
import com.ambitious.meetmeeplus.App.MyBounceInterpolator;
import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Response.UsersResponse;
import com.ambitious.meetmeeplus.Result.UsersResult;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.HashMap;
import java.util.Map;

import com.google.firebase.firestore.FirebaseFirestore;



public class HomeActivity extends AppCompatActivity implements View.OnClickListener, OnMapReadyCallback {

    private GoogleMap mMap;
    private AppCompatImageView img_show, img_hide;
    private LinearLayout status_lyt, setting_lyt, chat_lyt, profile_lyt, paln_lyt;
    private RelativeLayout r_lyt1, r_lyt2;
    private FrameLayout f_lyt;
    private Double latitude, longitude, new_latitude, new_longitude;
    private ImageView img_list;
    private CircleImageView profile_image;
    private TextView txt_pluse, txt_km, txt_minus, txt_zoomIn, txt_zCount, txt_zoomOut;
    private int distance = 200, zoomCount;
    private RelativeLayout rl_Loader;
    private float zoomSize = 16.75f;
    private String user_id, user_image, firebaseToken;
    private List<UsersResult> list;
    private Marker myMarker;
    private CheckBox chk_info;
    private ImageView img_gps;
    private String old_img = "";
    private boolean isFirst = true;
    private Handler handler;
    private boolean isMarkerRotating = false;

    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_home);


        if (!getData(this, "distance", "").equalsIgnoreCase("")) {

            distance = Integer.parseInt(getData(this, "distance", ""));

        }


        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        mapFragment.getMapAsync(this);


        findId();

        txt_km.setText(distance + " km");


        // 1. TU metódu iba voláme! (Definíciu odtiaľto úplne vymažte)

        getFirebaseToken();


        user_id = getData(this, "user_id", "");


        chk_info.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {

            @Override

            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                isFirst = true;

                loadMap();

            }

        });


        // 2. Spustíme testovací zápis do Firestore

        createTestMeeting();

    }



    private void getFirebaseToken() {

        FirebaseMessaging.getInstance().getToken()

                .addOnCompleteListener(new OnCompleteListener<String>() {

                    @Override

                    public void onComplete(@NonNull Task<String> task) {

                        if (!task.isSuccessful()) {

                            Log.w("Error", "Fetching FCM registration token failed", task.getException());

                            return;

                        }

                        firebaseToken = task.getResult();

                        Log.e("Token", "" + firebaseToken);

                    }

                });

    }


    @Override
    protected void onResume() {
        super.onResume();
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            Log.e("latitude", "--->" + latitude);
            Log.e("longitude", "--->" + longitude);

            Log.e("latitude", "--->" + String.format("%.5f", latitude));
            Log.e("longitude", "--->" + String.format("%.5f", longitude));
            getProfileCall(txt_km);
        } else {
            track.showSettingsAlert();
        }
    }

    private void locationUpdate() {
        handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {
                handler.postDelayed(this, 3000);
                try {
                    GPSTracker track = new GPSTracker(HomeActivity.this);
                    if (track.canGetLocation()) {
                        new_latitude = track.getLatitude();
                        new_longitude = track.getLongitude();

                        Log.e("New-->", new_latitude + " " + new_longitude);

                        Location startPoint = new Location("locationA");
                        startPoint.setLatitude(latitude);
                        startPoint.setLongitude(longitude);

                        Location endPoint = new Location("locationA");
                        endPoint.setLatitude(new_latitude);
                        endPoint.setLongitude(new_longitude);
                        double distance = startPoint.distanceTo(endPoint);

                        Log.e("distance", "---->" + distance);
                        if (distance > 100) {
                            if (myMarker != null) {
                                //float bearing = (float) bearingBetweenLocations(new LatLng(latitude, longitude), new LatLng(new_latitude, new_longitude));
                                //rotateMarker(myMarker, bearing);
                                moveVechile(myMarker, track.getLocation());
                                CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(new_latitude, new_longitude), 17);
                                mMap.animateCamera(location);
                                updateProfileCall(img_list);
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 3000);
    }

    private void findId() {
        img_show = findViewById(R.id.img_show);
        img_hide = findViewById(R.id.img_hide);
        r_lyt1 = findViewById(R.id.r_lyt1);
        r_lyt2 = findViewById(R.id.r_lyt2);
        f_lyt = findViewById(R.id.f_lyt);
        rl_Loader = findViewById(R.id.rl_Loader);
        chk_info = findViewById(R.id.chk_info);
        img_gps = findViewById(R.id.img_gps);

        txt_pluse = findViewById(R.id.txt_pluse);
        txt_km = findViewById(R.id.txt_km);
        txt_minus = findViewById(R.id.txt_minus);

        txt_zoomIn = findViewById(R.id.txt_zoomIn);
        txt_zCount = findViewById(R.id.txt_zCount);
        txt_zoomOut = findViewById(R.id.txt_zoomOut);

        profile_image = findViewById(R.id.profile_image);
        img_list = findViewById(R.id.img_list);

        status_lyt = findViewById(R.id.status_lyt);
        setting_lyt = findViewById(R.id.setting_lyt);
        chat_lyt = findViewById(R.id.chat_lyt);
        profile_lyt = findViewById(R.id.profile_lyt);
        paln_lyt = findViewById(R.id.paln_lyt);

        profile_image.setOnClickListener(this);
        img_list.setOnClickListener(this);

        profile_lyt.setOnClickListener(this);
        paln_lyt.setOnClickListener(this);

        img_show.setOnClickListener(this);
        img_hide.setOnClickListener(this);

        status_lyt.setOnClickListener(this);
        setting_lyt.setOnClickListener(this);
        chat_lyt.setOnClickListener(this);
        profile_lyt.setOnClickListener(this);
        paln_lyt.setOnClickListener(this);

        txt_pluse.setOnClickListener(this);
        txt_minus.setOnClickListener(this);
        txt_zoomIn.setOnClickListener(this);
        txt_zoomOut.setOnClickListener(this);
        txt_km.setOnClickListener(this);
        img_gps.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == img_show) {
            r_lyt2.setVisibility(View.GONE);
            r_lyt1.setVisibility(View.VISIBLE);
            final Animation myAnim = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.bounce1);
            MyBounceInterpolator interpolator = new MyBounceInterpolator(0.1, 20);
            myAnim.setInterpolator(interpolator);
            f_lyt.startAnimation(myAnim);
        } else if (view == img_hide) {
            r_lyt2.setVisibility(View.VISIBLE);
            r_lyt1.setVisibility(View.GONE);
        } else if (view == setting_lyt) {
            startActivity(new Intent(getApplicationContext(), SettingActivity.class));
        } else if (view == chat_lyt) {
            startActivity(new Intent(getApplicationContext(), HistoryActivity.class));
        } else if (view == paln_lyt) {
            startActivity(new Intent(getApplicationContext(), SubscriptionActivity.class));
        } else if (view == status_lyt) {
            startActivity(new Intent(getApplicationContext(), ShowStatusActivity.class));
        } else if (view == profile_lyt) {
            startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
        } else if (view == img_list) {
            startActivity(new Intent(getApplicationContext(), UserListActivity.class).putExtra("distance", "" + distance));
        } else if (view == profile_image) {
            startActivity(new Intent(getApplicationContext(), MyProfileActivity.class));
        } else if (view == txt_pluse) {
            loadKm(1);
        } else if (view == txt_minus) {
            loadKm(-1);
        } else if (view == txt_zoomIn) {
            mapZoom(true);
        } else if (view == txt_zoomOut) {
            mapZoom(false);
        } else if (view == txt_km) {
            showEditDialog();
        } else if (view == img_gps) {
            zoomSize = 16.75f;
            txt_zCount.setText("75");
            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);
        }
    }

    private void showEditDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(HomeActivity.this);
        View parentView = getLayoutInflater().inflate(R.layout.add_dis_dialog, null);
        dialog.setContentView(parentView);

        EditText edt_distance = dialog.findViewById(R.id.edt_distance);

        Button btn_cancel = dialog.findViewById(R.id.btn_cancel);
        Button btn_submit = dialog.findViewById(R.id.btn_submit);


        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!edt_distance.getText().toString().equalsIgnoreCase("")) {
                    distance = Integer.parseInt(edt_distance.getText().toString());
                    txt_km.setText(distance + " km");
                    saveData(HomeActivity.this, "distance", "" + distance);
                    isFirst = true;
                    loadMap();
                    dialog.dismiss();
                }
            }
        });

        dialog.show();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.setPadding(0, 0, 0, 100);
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();
            getMatchedUserCall(img_list);
            BitmapDrawable bitmapdraw = (BitmapDrawable) getResources().getDrawable(R.drawable.pin_marker);
            Bitmap b = bitmapdraw.getBitmap();
            Bitmap smallMarker = Bitmap.createScaledBitmap(b, 80, 120, false);

            myMarker = mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(latitude, longitude))
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));

            CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
            mMap.animateCamera(location);
            rl_Loader.setVisibility(View.VISIBLE);
            getUsersCall(img_list);
            locationUpdate();
        } else {
            track.showSettingsAlert();
        }

        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                if (marker.getSnippet() != null) {
                    try {
                        startActivity(new Intent(HomeActivity.this, MatchProfileActivity.class).putExtra("parent_id", "" + new JSONObject(marker.getSnippet()).getString("user_id")));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    private void getUsersCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_users(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude), "" + distance);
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
                            Gson gson = new Gson();
                            UsersResponse usersResponse = gson.fromJson(responseData, UsersResponse.class);
                            list = usersResponse.getResult();
//                            Log.e("Get Users", "---->Success");
                            JSONArray result = object.getJSONArray("result");
                            Log.e("list", "--->" + list.size());


                            for (int i = 0; i < list.size(); i++) {
                                if (list.get(i).getLat() != null && list.get(i).getLng() != null) {
                                    try {
                                        double lat = Double.parseDouble(list.get(i).getLat());
                                        double lng = Double.parseDouble(list.get(i).getLng());
                                        addCustomMarker(lat, lng, list.get(i).getUserImage(), list.get(i).getName(), "" + list.get(i).getDistance() + " km", "" + result.getJSONObject(i));

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                            if (chk_info.isChecked()) {
                                mMap.setInfoWindowAdapter(new MyInfoWindowAdapter());
                            } else {
                                mMap.setInfoWindowAdapter(null);
                            }

                        } else {
                            CustomSnakbar.showErrorSnakabar(HomeActivity.this, v, object.getString("result"));
                        }

                        if (isFirst) {
                            isFirst = false;
                            loadMap();
                        }

                    } else {
                        CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private Marker addCustomMarker(double latitude, double longitude, String image, String name, String distance, String data) {
        LatLng latLng = new LatLng(latitude, longitude);
        //  Log.e("Location of " + name, " :- " + latLng);
        Marker marker = null;

//        BitmapDrawable bitmapdraw = (BitmapDrawable) getResources().getDrawable(R.drawable.user_marker);
//        Bitmap b = bitmapdraw.getBitmap();
//        Bitmap imageBitmap = Bitmap.createScaledBitmap(b, 80, 120, false);

        Bitmap imageBitmap = createStoreMarker(image, name, distance);

        if (chk_info.isChecked()) {
            marker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .snippet(data)
                    .icon(BitmapDescriptorFactory.fromBitmap(imageBitmap)));
            marker.setTitle(name);
        } else {
            marker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .icon(BitmapDescriptorFactory.fromBitmap(imageBitmap)));
        }
        return marker;
    }

    private Bitmap createStoreMarker(String image, String name, String distance) {
        Bitmap bitmap = null;
        try {
            View markerLayout = getLayoutInflater().inflate(R.layout.view_custom_marker, null);

            ImageView markimage = markerLayout.findViewById(R.id.markimage);
            TextView txt_name = (TextView) markerLayout.findViewById(R.id.txt_name);
            TextView txt_distance = (TextView) markerLayout.findViewById(R.id.txt_distance);
            try {

                txt_name.setText(name);
                txt_distance.setText(distance);

                Glide.with(HomeActivity.this)
                        .load(image)
                        .into(markimage);

            } catch (Exception e) {
                e.printStackTrace();
            }

            markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());

            bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            markerLayout.draw(canvas);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    //-------------------------------------------------------------

    private void loadMap() {
        mMap.clear();
        Log.e("Map clear--->", "onMapReady");
        GPSTracker track = new GPSTracker(this);
        if (track.canGetLocation()) {
            latitude = track.getLatitude();
            longitude = track.getLongitude();

            BitmapDrawable bitmapdraw = (BitmapDrawable) getResources().getDrawable(R.drawable.pin_marker);
            Bitmap b = bitmapdraw.getBitmap();
            Bitmap smallMarker = Bitmap.createScaledBitmap(b, 80, 120, false);

            myMarker = mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(latitude, longitude))
                    .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));

        } else {
            track.showSettingsAlert();
        }
        getUsersCall(img_list);
    }

    private void getProfileCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_profile(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude));
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            Log.e("Get Profile", "---->Success");

                            if (!object.getString("register_id").equalsIgnoreCase(firebaseToken)) {
                                saveData(HomeActivity.this, "ldata", null);
                                saveData(HomeActivity.this, "user_id", null);
                                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                                finish();
                            } else {
                                user_image = object.getString("user_image");
                                Glide.with(HomeActivity.this)
                                        .load(user_image)
                                        .placeholder(R.drawable.logo_1)
                                        .into(profile_image);
                            }

                        } else {
                            CustomSnakbar.showErrorSnakabar(HomeActivity.this, v, object.getString("result"));
                            saveData(getApplicationContext(), "ldata", null);
                            saveData(getApplicationContext(), "user_id", null);
                            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                    } else {
                        CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void getMatchedUserCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().get_matched_user(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude), ".300");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        //System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            object = object.getJSONObject("result");
                            Log.e("Get Profile", "---->Success");
                            if (!object.getString("match_percent").equalsIgnoreCase("0")) {
                                showMatchUser(object);
                            }
                        } else {
                            //  CustomSnakbar.showErrorSnakabar(HomeActivity.this, v, object.getString("result"));
                        }
                    } else {
                        CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void showMatchUser(JSONObject object) {

        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dialog.setCanceledOnTouchOutside(false);
        View parentView = getLayoutInflater().inflate(R.layout.show_match_dialog, null);
        dialog.setContentView(parentView);

        ImageView img_close = dialog.findViewById(R.id.img_close);
        ImageView img_user = dialog.findViewById(R.id.img_user);
        AppCompatTextView txt_name = dialog.findViewById(R.id.txt_name);
        AppCompatTextView txt_age = dialog.findViewById(R.id.txt_age);

        try {
            Glide.with(HomeActivity.this)
                    .load(object.getString("user_image"))
                    .placeholder(R.drawable.logo_1)
                    .into(img_user);
            txt_name.setText(object.getString("name"));
            txt_age.setText(object.getString("age") + " Years");
        } catch (Exception e) {
            e.printStackTrace();
        }

        img_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        img_user.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(HomeActivity.this, MatchProfileActivity.class).putExtra("parent_id", object.getString("user_id")));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        dialog.show();
    }

    private void updateProfileCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().update_profile(user_id, "" + String.format("%.5f", latitude), "" + String.format("%.5f", longitude));
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // rl_Loader.setVisibility(View.GONE);
                try {
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        // System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Log.e("Profile Update", "---->Success");
                        } else {
                            CustomSnakbar.showErrorSnakabar(HomeActivity.this, v, object.getString("result"));
                        }

                    } else {
                        CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.str_fail));
                    }

                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE);
                CustomSnakbar.showSnakabar(HomeActivity.this, v, getString(R.string.connection_error));
            }
        });
    }

    private void mapZoom(Boolean status) {
        zoomCount = Integer.parseInt(txt_zCount.getText().toString().replace(" %", ""));
        if (status) {
            if (zoomCount < 100) {
                zoomCount = zoomCount + 5;
                zoomSize = zoomSize + 0.85f;
                txt_zCount.setText("" + zoomCount);
                CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
                mMap.animateCamera(location);
            }
        } else {
            if (zoomCount > 0) {
                zoomCount = zoomCount - 5;
                zoomSize = zoomSize - 0.85f;
                txt_zCount.setText("" + zoomCount);
                CameraUpdate location = CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), zoomSize);
                mMap.animateCamera(location);
            }
        }


    }

    private void loadKm(int i) {
        distance = Integer.parseInt(txt_km.getText().toString().replace(" km", ""));
        distance = distance + i;
        txt_km.setText(distance + " km");
        saveData(HomeActivity.this, "distance", "" + distance);
        isFirst = true;
        loadMap();
    }

    class MyInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {

        @Nullable
        @Override
        public View getInfoContents(@NonNull Marker marker) {
            View myContentsView = getLayoutInflater().inflate(R.layout.custom_info_contents, null);
            if (marker.getSnippet() != null) {
                try {
                    String data = marker.getSnippet();

                    Log.e("data", "--->" + data);

                    JSONObject object = new JSONObject(data);

                    CircleImageView user_img = ((CircleImageView) myContentsView.findViewById(R.id.user_image));
                    AppCompatTextView txt_name = ((AppCompatTextView) myContentsView.findViewById(R.id.txt_name));
                    AppCompatTextView txt_distance = ((AppCompatTextView) myContentsView.findViewById(R.id.txt_distance));
                    ProgressBar progress = ((ProgressBar) myContentsView.findViewById(R.id.progress));

                    String img_url = object.getString("user_image");

                    txt_name.setText(object.getString("name") + " (" + object.getString("age") + ")");
                    txt_distance.setText(object.getString("distance") + " km");

                    Log.e("img_url", "--> " + img_url);


                    Glide.with(HomeActivity.this)
                            .load(img_url)
                            .into(new CustomTarget<Drawable>() {
                                @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
                                @Override
                                public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                                    //user_img.setBackground(resource);
                                    user_img.setImageDrawable(resource);
                                    progress.setVisibility(View.GONE);
                                    if (!TextUtils.equals(img_url, old_img)) {
                                        old_img = img_url;
                                        marker.showInfoWindow();
                                    }
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {

                                }
                            });


                } catch (JSONException e) {
                    e.printStackTrace();
                }


                return myContentsView;
            }
            return null;
        }

        @Nullable
        @Override
        public View getInfoWindow(@NonNull Marker marker) {
            return null;
        }
    }

    public void moveVechile(final Marker myMarker, final Location finalPosition) {

        final LatLng startPosition = myMarker.getPosition();

        final Handler handler = new Handler();
        final long start = SystemClock.uptimeMillis();
        final Interpolator interpolator = new AccelerateDecelerateInterpolator();
        final float durationInMs = 3000;
        final boolean hideMarker = false;

        handler.post(new Runnable() {
            long elapsed;
            float t;
            float v;

            @Override
            public void run() {
                // Calculate progress using interpolator
                elapsed = SystemClock.uptimeMillis() - start;
                t = elapsed / durationInMs;
                v = interpolator.getInterpolation(t);

                LatLng currentPosition = new LatLng(
                        startPosition.latitude * (1 - t) + (finalPosition.getLatitude()) * t,
                        startPosition.longitude * (1 - t) + (finalPosition.getLongitude()) * t);
                myMarker.setPosition(currentPosition);
                // myMarker.setRotation(finalPosition.getBearing());


                // Repeat till progress is completeelse
                if (t < 1) {
                    // Post again 16ms later.
                    handler.postDelayed(this, 16);
                    // handler.postDelayed(this, 100);
                } else {
                    if (hideMarker) {
                        myMarker.setVisible(false);
                    } else {
                        myMarker.setVisible(true);
                    }
                }
            }
        });

        latitude = new_latitude;
        longitude = new_longitude;

    }

    private void rotateMarker(final Marker marker, final float toRotation) {
        if (!isMarkerRotating) {
            final Handler handler = new Handler();
            final long start = SystemClock.uptimeMillis();
            final float startRotation = marker.getRotation();
            final long duration = 2000;

            final Interpolator interpolator = new LinearInterpolator();

            handler.post(new Runnable() {
                @Override
                public void run() {
                    isMarkerRotating = true;

                    long elapsed = SystemClock.uptimeMillis() - start;
                    float t = interpolator.getInterpolation((float) elapsed / duration);

                    float rot = t * toRotation + (1 - t) * startRotation;

                    float bearing = -rot > 180 ? rot / 2 : rot;

                    marker.setRotation(bearing);

                    if (t < 1.0) {
                        // Post again 16ms later.
                        handler.postDelayed(this, 16);
                    } else {
                        isMarkerRotating = false;
                    }
                }
            });
        }
    }

    private double bearingBetweenLocations(LatLng latLng1, LatLng latLng2) {

        double dLon = (latLng2.longitude - latLng1.longitude);
        double y = Math.sin(dLon) * Math.cos(latLng2.latitude);
        double x = Math.cos(latLng1.latitude) * Math.sin(latLng2.latitude) - Math.sin(latLng1.latitude) * Math.cos(latLng2.latitude) * Math.cos(dLon);
        double brng = Math.toDegrees((Math.atan2(y, x)));
        brng = (360 - ((brng + 360) % 360));

        return brng;
    }

    private void createTestMeeting() {

        // Inicializácia Firestore

        FirebaseFirestore db = FirebaseFirestore.getInstance();


        // Príprava testovacích dát (pár kľúč-hodnota)

        Map<String, Object> meeting = new HashMap<>();

        meeting.put("title", "Prvé automatické stretnutie");

        meeting.put("location", "Bratislava, Slovensko");

        meeting.put("participants_count", 1);


        // Zápis do kolekcie "public_data"

        // Firestore automaticky vytvorí túto kolekciu, ak ešte neexistuje!

        db.collection("public_data")

                .add(meeting)

                .addOnSuccessListener(documentReference -> {

                    android.util.Log.d("FirestoreSuccess", "Úspech! Kolekcia bola vytvorená. ID dokumentu: " + documentReference.getId());

                })

                .addOnFailureListener(e -> {

                    android.util.Log.e("FirestoreError", "Chyba pri automatickom zápise", e);

                });

    }



}