package com.ambitious.meetmeeplus.Activity;

import static com.ambitious.meetmeeplus.App.Config.PAYMENT_KEY;
import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.ambitious.meetmeeplus.App.AppConfig;
import com.ambitious.meetmeeplus.App.CustomSnakbar;
import com.ambitious.meetmeeplus.App.MonthYearPickerDialog;
import com.ambitious.meetmeeplus.Payment.CreditCardFormatTextWatcher;
import com.ambitious.meetmeeplus.R;
import com.stripe.android.ApiResultCallback;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.Stripe;
import com.stripe.android.model.CardParams;
import com.stripe.android.model.Token;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageView back_btn;
    private AppCompatEditText edt_name, edt_number, edt_date, edt_cvv;
    private String user_id, plan_id, amount, name, number, date, cvv, token_id;
    private int expireMonth, expireYear;
    private RelativeLayout rl_Loader;
    private AppCompatButton btn_submit;
    private MonthYearPickerDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // 1. KROK: Inicializácia Stripe konfigurácie cez bezpečný PAYMENT_KEY
        PaymentConfiguration.init(this, PAYMENT_KEY);

        user_id = getData(this, "user_id", "");
        findId();

        // Načítanie hodnôt z Intentu
        if (getIntent().getExtras() != null) {
            plan_id = getIntent().getExtras().getString("plan_id");
            amount = getIntent().getExtras().getString("amount");
        }

        edt_number.addTextChangedListener(new CreditCardFormatTextWatcher(edt_number));

        pd = new MonthYearPickerDialog();
        pd.setListener(new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int i2) {
                expireMonth = month;
                expireYear = year;
                date = String.format(Locale.US, "%02d/%d", month, year);
                edt_date.setText(date);
            }
        });
    }

    private void findId() {
        back_btn = findViewById(R.id.back_btn);
        edt_name = findViewById(R.id.edt_name);
        edt_number = findViewById(R.id.edt_number);
        edt_date = findViewById(R.id.edt_date);
        edt_cvv = findViewById(R.id.edt_cvv);
        rl_Loader = findViewById(R.id.rl_Loader);
        btn_submit = findViewById(R.id.btn_submit);

        back_btn.setOnClickListener(this);
        btn_submit.setOnClickListener(this);
        edt_date.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view == back_btn) {
            finish();
        } else if (view == edt_date) {
            pd.show(getSupportFragmentManager(), "Select Expire Date");
        } else if (view == btn_submit) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(btn_submit.getWindowToken(), 0);
            }
            validateData();
        }
    }

    private void validateData() {
        name = edt_name.getText().toString().trim();
        number = edt_number.getText().toString().replaceAll("\\s+", ""); // Odstránenie medzier
        date = edt_date.getText().toString().trim();
        cvv = edt_cvv.getText().toString().trim();

        if (name.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_name, getString(R.string.holder_name_msg));
        } else if (number.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_number, getString(R.string.card_number_msg));
        } else if (date.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_date, getString(R.string.expire_msg));
        } else if (cvv.isEmpty()) {
            CustomSnakbar.showErrorSnakabar(this, edt_cvv, getString(R.string.cvv_msg));
        } else {
            rl_Loader.setVisibility(View.VISIBLE); // Zapneme loader [1]

            // Vytvorenie nového objektu CardParams namiesto Card
            CardParams cardParams = new CardParams(number, expireMonth, expireYear, cvv, name);

            payment(cardParams);
        }
    }

    private void payment(CardParams cardParams) {
        // OPRAVENÉ: Používame bezpečný PAYMENT_KEY namiesto tajného kľúča
        Stripe stripe = new Stripe(PaymentActivity.this, PAYMENT_KEY);
        stripe.createCardToken(
                cardParams,
                new ApiResultCallback<Token>() {
                    @Override
                    public void onSuccess(@NonNull Token token) {
                        token_id = token.getId();
                        Log.e("token_id", "------>" + token_id);
                        updateMembershipCall(back_btn); // Volanie API pre zápis členstva
                    }

                    @Override
                    public void onError(@NonNull Exception error) {
                        rl_Loader.setVisibility(View.GONE); // Skryť loader v prípade chyby [1]
                        Toast.makeText(PaymentActivity.this, "Stripe Chyba: " + error.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                        Log.e("Error", "Stripe Error: " + error.toString());
                    }
                });
    }

    private void updateMembershipCall(final View v) {
        Call<ResponseBody> call = AppConfig.loadInterface().update_membership(user_id, plan_id, token_id);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                rl_Loader.setVisibility(View.GONE); // Skryť loader pri odpovedi [1]
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        String responseData = response.body().string();
                        JSONObject object = new JSONObject(responseData);
                        System.out.println("Login" + object);
                        if (object.getString("status").equals("1")) {
                            Toast.makeText(PaymentActivity.this, "Úspešne predplatené!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            CustomSnakbar.showErrorSnakabar(PaymentActivity.this, v, object.getString("result"));
                        }
                    } else {
                        CustomSnakbar.showSnakabar(PaymentActivity.this, v, getString(R.string.str_fail));
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                    CustomSnakbar.showSnakabar(PaymentActivity.this, v, "Chyba spracovania odpovede.");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                rl_Loader.setVisibility(View.GONE); // Skryť loader v prípade výpadku siete [1]
                CustomSnakbar.showSnakabar(PaymentActivity.this, v, getString(R.string.connection_error));
            }
        });
    }
}
