package com.all;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if the app was opened via a Deep Link (QR Code)
        Intent intent = getIntent();
        Uri data = intent.getData();

        if (data != null && data.getHost() != null && data.getHost().contains("github.io")) {
            // If opened via GitHub QR code, skip splash delay and go to menu
            String tableNumber = data.getQueryParameter("table");
            
            Intent nextIntent = new Intent(MainActivity.this, CategoryActivity.class);
            if (tableNumber != null) {
                nextIntent.putExtra("TABLE_NUMBER", tableNumber);
            }
            startActivity(nextIntent);
            finish();
        } else {
            // Normal app launch: Show splash screen
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent splashIntent = new Intent(MainActivity.this, ChoiceActivity.class);
                    startActivity(splashIntent);
                    finish();
                }
            }, SPLASH_DELAY);
        }
    }
}