package com.example.dingcan.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.CartItem;
import com.example.dingcan.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class CartDao {

    private final DatabaseHelper dbHelper;

    public CartDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public List<CartItem> getAll() {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("cart", null,
                "user_id = ?", new String[]{Constants.DEFAULT_USER_ID},
                null, null, null);

        while (cursor.moveToNext()) {
            list.add(cursorToCartItem(cursor));
        }
        cursor.close();
        return list;
    }

    public void add(CartItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.query("cart", null,
                "dish_id = ? AND user_id = ?",
                new String[]{String.valueOf(item.getDishId()), Constants.DEFAULT_USER_ID},
                null, null, null);

        if (cursor.moveToFirst()) {
            int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
            ContentValues values = new ContentValues();
            values.put("quantity", currentQty + item.getQuantity());
            db.update("cart", values,
                    "dish_id = ? AND user_id = ?",
                    new String[]{String.valueOf(item.getDishId()), Constants.DEFAULT_USER_ID});
        } else {
            ContentValues values = new ContentValues();
            values.put("user_id", Constants.DEFAULT_USER_ID);
            values.put("dish_id", item.getDishId());
            values.put("dish_name", item.getDishName());
            values.put("price", item.getPrice());
            values.put("quantity", item.getQuantity());
            values.put("merchant_id", item.getMerchantId());
            values.put("merchant_name", item.getMerchantName());
            values.put("image_res_id", item.getImageResId());
            db.insert("cart", null, values);
        }
        cursor.close();
    }

    public void updateQuantity(long dishId, int quantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (quantity <= 0) {
            remove(dishId);
        } else {
            ContentValues values = new ContentValues();
            values.put("quantity", quantity);
            db.update("cart", values,
                    "dish_id = ? AND user_id = ?",
                    new String[]{String.valueOf(dishId), Constants.DEFAULT_USER_ID});
        }
    }

    public void remove(long dishId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("cart", "dish_id = ? AND user_id = ?",
                new String[]{String.valueOf(dishId), Constants.DEFAULT_USER_ID});
    }

    public void clear() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("cart", "user_id = ?", new String[]{Constants.DEFAULT_USER_ID});
    }

    public double getTotalPrice() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(price * quantity) FROM cart WHERE user_id = ?",
                new String[]{Constants.DEFAULT_USER_ID});
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public long getMerchantId() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("cart",
                new String[]{"merchant_id"},
                "user_id = ?", new String[]{Constants.DEFAULT_USER_ID},
                null, null, null, "1");
        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();
        return id;
    }

    private CartItem cursorToCartItem(Cursor c) {
        CartItem item = new CartItem();
        item.setDishId(c.getLong(c.getColumnIndexOrThrow("dish_id")));
        item.setDishName(c.getString(c.getColumnIndexOrThrow("dish_name")));
        item.setPrice(c.getDouble(c.getColumnIndexOrThrow("price")));
        item.setQuantity(c.getInt(c.getColumnIndexOrThrow("quantity")));
        item.setMerchantId(c.getLong(c.getColumnIndexOrThrow("merchant_id")));
        item.setMerchantName(c.getString(c.getColumnIndexOrThrow("merchant_name")));
        item.setImageResId(c.getString(c.getColumnIndexOrThrow("image_res_id")));
        return item;
    }
}
