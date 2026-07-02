package com.example.dingcan.db;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDao {

    private final DatabaseHelper dbHelper;

    public CategoryDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public List<Category> getByMerchantId(long merchantId) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("categories", null,
                "merchant_id = ?", new String[]{String.valueOf(merchantId)},
                null, null, "sort_order ASC");

        while (cursor.moveToNext()) {
            list.add(cursorToCategory(cursor));
        }
        cursor.close();
        return list;
    }

    private Category cursorToCategory(Cursor c) {
        Category cat = new Category();
        cat.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        cat.setName(c.getString(c.getColumnIndexOrThrow("name")));
        cat.setMerchantId(c.getLong(c.getColumnIndexOrThrow("merchant_id")));
        cat.setSortOrder(c.getInt(c.getColumnIndexOrThrow("sort_order")));
        return cat;
    }
}
