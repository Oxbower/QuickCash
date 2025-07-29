package com.example.quickcash.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.quickcash.BuildConfig;
import com.example.quickcash.RunApp;
import com.example.quickcash.utils.lib.Logger;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

public class PayPal extends RunApp {
    protected ActivityResultLauncher<Intent> payPalActivityResultLauncher;
    protected PayPalConfiguration payPalConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurePayPal();
        initPayPalActivity();
        processPayment();
    }

    protected void configurePayPal() {
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(BuildConfig.PAYPAL_CLIENT_ID);
    }

    protected void initPayPalActivity() {
        payPalActivityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        final PaymentConfirmation confirmation = result.getData().getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION);
                        if (confirmation != null) {
                            try {
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                JSONObject payObj = new JSONObject(paymentDetails);
                                String payId = payObj.getJSONObject("response").getString("id");
                                String state = payObj.getJSONObject("response").getString("state");
                                //paymentTextView.setText(String.format("Payment", state, payId));
                            } catch (JSONException e) {
                                Logger.error("PayPal", "Error completing transaction");
                            }
                        }
                    } else if (result.getResultCode() == PaymentActivity.RESULT_EXTRAS_INVALID) {
                        Logger.debug("Paypal", "Launcher Invalid");
                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        Logger.debug("Paypal", "Launcher Cancelled");
                    }
                });
    }

    protected void processPayment() {
        //Intent svc = new Intent(this, PayPalService.class);
        //svc.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
        //startService(svc);

        final String amount = "1000"; //switch this to value listed in db
        final PayPalPayment payment = new PayPalPayment(new BigDecimal(
                amount), "CAD", "QuickCash Transaction Complete", PayPalPayment.PAYMENT_INTENT_SALE);

        final Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payment);
        payPalActivityResultLauncher.launch(intent);
    }
}
