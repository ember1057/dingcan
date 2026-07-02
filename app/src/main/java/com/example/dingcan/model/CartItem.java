package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 购物车条目模型
 */
public class CartItem implements Serializable {
    private long dishId;
    private String dishName;
    private double price;
    private int quantity;
    private long merchantId;
    private String merchantName;
    private String imageResId;

    public CartItem() {}

    public CartItem(long dishId, String dishName, double price, int quantity,
                    long merchantId, String merchantName, String imageResId) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.price = price;
        this.quantity = quantity;
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.imageResId = imageResId;
    }

    public long getDishId() { return dishId; }
    public void setDishId(long dishId) { this.dishId = dishId; }

    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getMerchantId() { return merchantId; }
    public void setMerchantId(long merchantId) { this.merchantId = merchantId; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public String getImageResId() { return imageResId; }
    public void setImageResId(String imageResId) { this.imageResId = imageResId; }
}
