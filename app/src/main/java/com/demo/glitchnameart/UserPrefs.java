package com.demo.glitchnameart;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPrefs {
    private static final String PREF_NAME = "UserAccount";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public UserPrefs(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void registerUser(String username, String email, String password) {
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }

    public boolean login(String email, String password) {
        String savedEmail = pref.getString(KEY_EMAIL, "");
        String savedPass = pref.getString(KEY_PASSWORD, "");
        if (email.equals(savedEmail) && password.equals(savedPass)) {
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.apply();
            return true;
        }
        return false;
    }

    public void logout() {
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUsername() { return pref.getString(KEY_USERNAME, "User"); }
    public String getEmail() { return pref.getString(KEY_EMAIL, ""); }
    
    public void updatePassword(String newPass) {
        editor.putString(KEY_PASSWORD, newPass);
        editor.apply();
    }
}
