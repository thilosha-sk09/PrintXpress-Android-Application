package com.printxpress.app.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.printxpress.app.R;
import com.printxpress.app.ui.MainActivity;

/** Creates the notification channels and shows system notifications. */
public final class NotificationHelper {

    public static final String CHANNEL_ORDERS = "orders";
    public static final String CHANNEL_OFFERS = "offers";

    private NotificationHelper() { }

    public static void createChannels(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;

        NotificationChannel orders = new NotificationChannel(CHANNEL_ORDERS, "Order updates",
                NotificationManager.IMPORTANCE_HIGH);
        orders.setDescription("Order confirmation and progress alerts");

        NotificationChannel offers = new NotificationChannel(CHANNEL_OFFERS, "Offers and promotions",
                NotificationManager.IMPORTANCE_DEFAULT);
        offers.setDescription("Seasonal promotions and discounts");

        manager.createNotificationChannel(orders);
        manager.createNotificationChannel(offers);
    }

    public static void show(Context context, String type, String title, String message) {
        // On Android 13+ the user has to allow notifications first. If they said no, the
        // alert is still saved in the in-app notification centre, so nothing is lost.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String channel = Constants.NOTE_OFFER.equals(type) ? CHANNEL_OFFERS : CHANNEL_ORDERS;
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_print)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE),
                builder.build());
    }
}
