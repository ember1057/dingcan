package com.example.dingcan.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.dingcan.model.Order;
import com.example.dingcan.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    private final DatabaseHelper dbHelper;

    public OrderDao() {
        this.dbHelper = DatabaseHelper.getInstance();
    }

    public long createOrder(Order order, List<OrderItem> items) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("order_number", order.getOrderNumber());
            values.put("merchant_id", order.getMerchantId());
            values.put("merchant_name", order.getMerchantName());
            values.put("total_price", order.getTotalPrice());
            values.put("delivery_fee", order.getDeliveryFee());
            values.put("status", order.getStatus());
            values.put("created_at", order.getCreatedAt());
            values.put("address", order.getAddress());
            values.put("note", order.getNote());

            long orderId = db.insert("orders", null, values);

            for (OrderItem item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put("order_id", orderId);
                itemValues.put("dish_id", item.getDishId());
                itemValues.put("dish_name", item.getDishName());
                itemValues.put("price", item.getPrice());
                itemValues.put("quantity", item.getQuantity());
                db.insert("order_items", null, itemValues);
            }

            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public List<Order> getAll() {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("orders", null,
                null, null, null, null, "created_at DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToOrder(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Order> getByStatus(String status) {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("orders", null,
                "status = ?", new String[]{status},
                null, null, "created_at DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToOrder(cursor));
        }
        cursor.close();
        return list;
    }

    public Order getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("orders", null,
                "id = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Order order = null;
        if (cursor.moveToFirst()) {
            order = cursorToOrder(cursor);
        }
        cursor.close();
        return order;
    }

    public List<OrderItem> getOrderItems(long orderId) {
        List<OrderItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("order_items", null,
                "order_id = ?", new String[]{String.valueOf(orderId)},
                null, null, null);

        while (cursor.moveToNext()) {
            OrderItem item = new OrderItem();
            item.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            item.setOrderId(cursor.getLong(cursor.getColumnIndexOrThrow("order_id")));
            item.setDishId(cursor.getLong(cursor.getColumnIndexOrThrow("dish_id")));
            item.setDishName(cursor.getString(cursor.getColumnIndexOrThrow("dish_name")));
            item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
            item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
            list.add(item);
        }
        cursor.close();
        return list;
    }

    public void updateStatus(long orderId, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", status);
        db.update("orders", values, "id = ?", new String[]{String.valueOf(orderId)});
    }

    /**
     * 删除订单（同时删除关联的订单项）
     */
    public void deleteOrder(long orderId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("order_items", "order_id = ?", new String[]{String.valueOf(orderId)});
        db.delete("orders", "id = ?", new String[]{String.valueOf(orderId)});
    }

    private Order cursorToOrder(Cursor c) {
        Order o = new Order();
        o.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        o.setOrderNumber(c.getString(c.getColumnIndexOrThrow("order_number")));
        o.setMerchantId(c.getLong(c.getColumnIndexOrThrow("merchant_id")));
        o.setMerchantName(c.getString(c.getColumnIndexOrThrow("merchant_name")));
        o.setTotalPrice(c.getDouble(c.getColumnIndexOrThrow("total_price")));
        o.setDeliveryFee(c.getDouble(c.getColumnIndexOrThrow("delivery_fee")));
        o.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        o.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
        o.setAddress(c.getString(c.getColumnIndexOrThrow("address")));
        o.setNote(c.getString(c.getColumnIndexOrThrow("note")));
        return o;
    }
}
