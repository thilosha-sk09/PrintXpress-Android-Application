package com.printxpress.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers which user is logged in. Only the user id is kept - never the password. */
public class SessionManager {

    private static final String PREFS = "printxpress_session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(int userId) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public void logout() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }

    public boolean isLoggedIn() {
        return getUserId() > 0;
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, 0);
    }
}
