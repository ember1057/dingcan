package com.example.dingcan.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.Merchant;

import java.util.ArrayList;
import java.util.List;

public class MerchantDao {

    private final DatabaseHelper dbHelper;

    public MerchantDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public List<Merchant> getAllOpen() {
        List<Merchant> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("merchants", null,
                "is_open = ?", new String[]{"1"},
                null, null, "rating DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToMerchant(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Merchant> search(String keyword) {
        List<Merchant> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("merchants", null,
                "name LIKE ? AND is_open = ?",
                new String[]{"%" + keyword + "%", "1"},
                null, null, "rating DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToMerchant(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Merchant> getByCategoryTag(String tag) {
        List<Merchant> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("merchants", null,
                "category_tag = ? AND is_open = ?",
                new String[]{tag, "1"},
                null, null, "rating DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToMerchant(cursor));
        }
        cursor.close();
        return list;
    }

    public Merchant getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("merchants", null,
                "id = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Merchant merchant = null;
        if (cursor.moveToFirst()) {
            merchant = cursorToMerchant(cursor);
        }
        cursor.close();
        return merchant;
    }

    private Merchant cursorToMerchant(Cursor c) {
        Merchant m = new Merchant();
        m.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        m.setName(c.getString(c.getColumnIndexOrThrow("name")));
        m.setLogoResId(c.getString(c.getColumnIndexOrThrow("logo_res_id")));
        m.setRating(c.getDouble(c.getColumnIndexOrThrow("rating")));
        m.setMonthlySales(c.getInt(c.getColumnIndexOrThrow("monthly_sales")));
        m.setMinPrice(c.getDouble(c.getColumnIndexOrThrow("min_price")));
        m.setDeliveryFee(c.getDouble(c.getColumnIndexOrThrow("delivery_fee")));
        m.setDeliveryTime(c.getString(c.getColumnIndexOrThrow("delivery_time")));
        m.setDistance(c.getString(c.getColumnIndexOrThrow("distance")));
        m.setAnnouncement(c.getString(c.getColumnIndexOrThrow("announcement")));
        m.setIsOpen(c.getInt(c.getColumnIndexOrThrow("is_open")));
        m.setCategoryTag(c.getString(c.getColumnIndexOrThrow("category_tag")));
        m.setBannerResId(c.getString(c.getColumnIndexOrThrow("banner_res_id")));
        return m;
    }
}
