package com.example.dingcan.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.UserProfile;
import com.example.dingcan.utils.Constants;

public class UserDao {

    private final DatabaseHelper dbHelper;

    public UserDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public UserProfile getCurrentUser() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("user_profile", null,
                "user_id = ?", new String[]{Constants.DEFAULT_USER_ID},
                null, null, null);

        UserProfile user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUserProfile(cursor);
        }
        cursor.close();
        return user;
    }

    public void update(UserProfile user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", Constants.DEFAULT_USER_ID);
        values.put("nickname", user.getNickname());
        values.put("phone", user.getPhone());
        values.put("avatar_res_id", user.getAvatarResId());
        values.put("default_address", user.getDefaultAddress());
        // REPLACE 先删后插，保证数据一定存在
        db.replace("user_profile", null, values);
    }

    private UserProfile cursorToUserProfile(Cursor c) {
        UserProfile u = new UserProfile();
        u.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        u.setUserId(c.getString(c.getColumnIndexOrThrow("user_id")));
        u.setNickname(c.getString(c.getColumnIndexOrThrow("nickname")));
        u.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        u.setAvatarResId(c.getString(c.getColumnIndexOrThrow("avatar_res_id")));
        u.setDefaultAddress(c.getString(c.getColumnIndexOrThrow("default_address")));
        return u;
    }
}
