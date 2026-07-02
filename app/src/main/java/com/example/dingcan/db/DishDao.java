package com.example.dingcan.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.Dish;

import java.util.ArrayList;
import java.util.List;

public class DishDao {

    private final DatabaseHelper dbHelper;

    public DishDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public List<Dish> getByMerchantId(long merchantId) {
        List<Dish> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("dishes", null,
                "merchant_id = ?", new String[]{String.valueOf(merchantId)},
                null, null, "monthly_sales DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToDish(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Dish> getByCategoryId(long categoryId) {
        List<Dish> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("dishes", null,
                "category_id = ?", new String[]{String.valueOf(categoryId)},
                null, null, "monthly_sales DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToDish(cursor));
        }
        cursor.close();
        return list;
    }

    public Dish getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("dishes", null,
                "id = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Dish dish = null;
        if (cursor.moveToFirst()) {
            dish = cursorToDish(cursor);
        }
        cursor.close();
        return dish;
    }

    public List<Dish> getRecommended(int limit) {
        List<Dish> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("dishes", null,
                "is_recommended = ?", new String[]{"1"},
                null, null, "RANDOM()", String.valueOf(limit));

        while (cursor.moveToNext()) {
            list.add(cursorToDish(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Dish> search(String keyword) {
        List<Dish> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("dishes", null,
                "name LIKE ?", new String[]{"%" + keyword + "%"},
                null, null, "monthly_sales DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToDish(cursor));
        }
        cursor.close();
        return list;
    }

    private Dish cursorToDish(Cursor c) {
        Dish d = new Dish();
        d.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        d.setName(c.getString(c.getColumnIndexOrThrow("name")));
        d.setPrice(c.getDouble(c.getColumnIndexOrThrow("price")));
        d.setOriginalPrice(c.getDouble(c.getColumnIndexOrThrow("original_price")));
        d.setImageResId(c.getString(c.getColumnIndexOrThrow("image_res_id")));
        d.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        d.setMerchantId(c.getLong(c.getColumnIndexOrThrow("merchant_id")));
        d.setCategoryId(c.getLong(c.getColumnIndexOrThrow("category_id")));
        d.setMonthlySales(c.getInt(c.getColumnIndexOrThrow("monthly_sales")));
        d.setRating(c.getDouble(c.getColumnIndexOrThrow("rating")));
        d.setIsRecommended(c.getInt(c.getColumnIndexOrThrow("is_recommended")));
        d.setCalories(c.getInt(c.getColumnIndexOrThrow("calories")));
        d.setProtein(c.getDouble(c.getColumnIndexOrThrow("protein")));
        d.setFat(c.getDouble(c.getColumnIndexOrThrow("fat")));
        d.setCarbs(c.getDouble(c.getColumnIndexOrThrow("carbs")));
        return d;
    }
}
