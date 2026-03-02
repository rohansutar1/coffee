package com.all;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PaymentActivity extends AppCompatActivity {

    private Button btnShowQr, btnShowUpi, btnPayNow;
    private ImageView ivQrCode;
    private TextView tvUpiId;
    private double totalAmount;
    private ActivityResultLauncher<Intent> upiLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        totalAmount = getIntent().getDoubleExtra("total_amount", 0);

        btnShowQr = findViewById(R.id.btnShowQr);
        btnShowUpi = findViewById(R.id.btnShowUpi);
        btnPayNow = findViewById(R.id.btnPayNow);
        ivQrCode = findViewById(R.id.ivQrCode);
        tvUpiId = findViewById(R.id.tvUpiId);

        upiLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    btnPayNow.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Please confirm if payment was successful", Toast.LENGTH_LONG).show();
                });

        btnShowQr.setOnClickListener(v -> {
            ivQrCode.setVisibility(View.VISIBLE);
            tvUpiId.setVisibility(View.GONE);
            btnPayNow.setVisibility(View.VISIBLE);
        });

        btnShowUpi.setOnClickListener(v -> {
            Uri uri = new Uri.Builder()
                    .scheme("upi")
                    .authority("pay")
                    .appendQueryParameter("pa", "shreyassutar50-3@oksbi")
                    .appendQueryParameter("pn", "Shreyas Sutar")
                    .appendQueryParameter("am", String.valueOf(totalAmount))
                    .appendQueryParameter("cu", "INR")
                    .build();
            
            Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
            upiPayIntent.setData(uri);

            Intent chooser = Intent.createChooser(upiPayIntent, "Pay with");

            if (upiPayIntent.resolveActivity(getPackageManager()) != null) {
                upiLauncher.launch(chooser);
            } else {
                try {
                    upiLauncher.launch(chooser);
                } catch (Exception e) {
                    Toast.makeText(this, "No UPI app found. Please pay via QR or install a UPI app.", Toast.LENGTH_LONG).show();
                    btnPayNow.setVisibility(View.VISIBLE);
                }
            }
        });

        btnPayNow.setOnClickListener(v -> {
            Intent resultIntent = new Intent();
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
