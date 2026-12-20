package com.printxpress.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.AppNotification;
import com.printxpress.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    private final DatabaseHelper helper;

    public NotificationRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public void add(int userId, String title, String message, String type) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("title", title);
        v.put("message", message);
        v.put("type", type);
        v.put("is_read", 0);
        v.put("created_at", DateUtils.nowStamp());
        helper.getWritableDatabase().insert("notifications", null, v);
    }

    public List<AppNotification> getForUser(int userId) {
        List<AppNotification> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT notification_id, user_id, title, message, type, is_read, created_at "
                + "FROM notifications WHERE user_id = ? ORDER BY notification_id DESC",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                AppNotification n = new AppNotification();
                n.id = c.getInt(0);
                n.userId = c.getInt(1);
                n.title = c.getString(2);
                n.message = c.getString(3);
                n.type = c.getString(4);
                n.read = c.getInt(5) == 1;
                n.createdAt = c.getString(6);
                list.add(n);
            }
        }
        return list;
    }

    public int unreadCount(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0",
                new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public void markAllRead(int userId) {
        helper.getWritableDatabase().execSQL("UPDATE notifications SET is_read = 1 WHERE user_id = ?",
                new Object[]{userId});
    }
}
