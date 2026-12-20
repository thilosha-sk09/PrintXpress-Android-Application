package com.printxpress.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.printxpress.app.R;
import com.printxpress.app.util.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1400;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handler.postDelayed(() -> {
            boolean loggedIn = new SessionManager(this).isLoggedIn();
            startActivity(new Intent(this, loggedIn ? MainActivity.class : LoginActivity.class));
            finish();
        }, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        // don't leave a pending navigation behind if the screen is closed early
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
