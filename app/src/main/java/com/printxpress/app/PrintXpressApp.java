package com.printxpress.app;

import android.app.Application;

import com.printxpress.app.util.NotificationHelper;

public class PrintXpressApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannels(this);
    }
}
