package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 订单明细实体类
 */
public class OrderItem implements Serializable {
    private long id;
    private long orderId;
    private long dishId;
    private String dishName;
    private double price;
    private int quantity;

    public OrderItem() {}

    public OrderItem(long id, long orderId, long dishId, String dishName,
                     double price, int quantity) {
        this.id = id;
        this.orderId = orderId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.price = price;
        this.quantity = quantity;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }

    public long getDishId() { return dishId; }
    public void setDishId(long dishId) { this.dishId = dishId; }

    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getSubtotal() {
        return price * quantity;
    }
}
