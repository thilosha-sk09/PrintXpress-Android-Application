package com.printxpress.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.SavedDesign;
import com.printxpress.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class DesignRepository {

    private final DatabaseHelper helper;

    public DesignRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<SavedDesign> getForUser(int userId) {
        List<SavedDesign> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT design_id, user_id, title, text_content, artwork_uri, created_at "
                + "FROM saved_designs WHERE user_id = ? ORDER BY design_id DESC",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                SavedDesign d = new SavedDesign();
                d.id = c.getInt(0);
                d.userId = c.getInt(1);
                d.title = c.getString(2);
                d.textContent = c.getString(3);
                d.artworkUri = c.getString(4);
                d.createdAt = c.getString(5);
                list.add(d);
            }
        }
        return list;
    }

    public long add(int userId, String title, String text, String artworkUri) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("title", title.trim());
        v.put("text_content", text == null ? null : text.trim());
        v.put("artwork_uri", artworkUri);
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert("saved_designs", null, v);
    }

    public boolean delete(int designId) {
        return helper.getWritableDatabase().delete("saved_designs", "design_id = ?",
                new String[]{String.valueOf(designId)}) == 1;
    }
}
