package com.printxpress.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.User;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.PasswordUtils;
import com.printxpress.app.util.Validator;

public class UserRepository {

    private final DatabaseHelper helper;

    public UserRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public boolean emailExists(String email, int exceptUserId) {
        return exists("email", email.toLowerCase().trim(), exceptUserId);
    }

    public boolean phoneExists(String phone, int exceptUserId) {
        return exists("phone", Validator.normalizePhone(phone), exceptUserId);
    }

    private boolean exists(String column, String value, int exceptUserId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM users WHERE " + column + " = ? AND user_id <> ?",
                new String[]{value, String.valueOf(exceptUserId)})) {
            return c.moveToFirst();
        }
    }

    /** Returns the new user id, or -1 if it could not be saved. */
    public long register(String fullName, String email, String phone, String password) {
        String salt = PasswordUtils.newSalt();
        ContentValues v = new ContentValues();
        v.put("full_name", fullName.trim());
        v.put("email", isBlank(email) ? null : email.trim().toLowerCase());
        v.put("phone", isBlank(phone) ? null : Validator.normalizePhone(phone));
        v.put("salt", salt);
        v.put("password_hash", PasswordUtils.hash(password, salt));
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert("users", null, v);
    }

    /** Looks the user up by email or phone and checks the password. Returns null on failure. */
    public User login(String identifier, String password) {
        String id = identifier.trim();
        String column = id.contains("@") ? "email" : "phone";
        String value = id.contains("@") ? id.toLowerCase() : Validator.normalizePhone(id);

        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT user_id, full_name, email, phone, created_at, password_hash, salt "
                + "FROM users WHERE " + column + " = ?", new String[]{value})) {
            if (!c.moveToFirst()) return null;
            String hash = c.getString(5);
            String salt = c.getString(6);
            if (!PasswordUtils.matches(password, salt, hash)) return null;
            return read(c);
        }
    }

    public User getById(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT user_id, full_name, email, phone, created_at FROM users WHERE user_id = ?",
                new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? read(c) : null;
        }
    }

    public boolean updateProfile(int userId, String fullName, String email, String phone) {
        ContentValues v = new ContentValues();
        v.put("full_name", fullName.trim());
        v.put("email", isBlank(email) ? null : email.trim().toLowerCase());
        v.put("phone", isBlank(phone) ? null : Validator.normalizePhone(phone));
        return helper.getWritableDatabase().update("users", v, "user_id = ?",
                new String[]{String.valueOf(userId)}) == 1;
    }

    /** Changes the password only when the current one is right. */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (Cursor c = db.rawQuery("SELECT password_hash, salt FROM users WHERE user_id = ?",
                new String[]{String.valueOf(userId)})) {
            if (!c.moveToFirst()) return false;
            if (!PasswordUtils.matches(currentPassword, c.getString(1), c.getString(0))) return false;
        }
        String salt = PasswordUtils.newSalt();
        ContentValues v = new ContentValues();
        v.put("salt", salt);
        v.put("password_hash", PasswordUtils.hash(newPassword, salt));
        return db.update("users", v, "user_id = ?", new String[]{String.valueOf(userId)}) == 1;
    }

    private User read(Cursor c) {
        User u = new User();
        u.id = c.getInt(0);
        u.fullName = c.getString(1);
        u.email = c.getString(2);
        u.phone = c.getString(3);
        u.createdAt = c.getString(4);
        return u;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
