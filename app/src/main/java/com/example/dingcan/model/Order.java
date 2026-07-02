package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 订单实体类
 */
public class Order implements Serializable {
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_DELIVERING = "delivering";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";

    private long id;
    private String orderNumber;
    private long merchantId;
    private String merchantName;
    private double totalPrice;
    private double deliveryFee;
    private String status;
    private String createdAt;
    private String address;
    private String note;

    public Order() {}

    public Order(long id, String orderNumber, long merchantId, String merchantName,
                 double totalPrice, double deliveryFee, String status, String createdAt,
                 String address, String note) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.totalPrice = totalPrice;
        this.deliveryFee = deliveryFee;
        this.status = status;
        this.createdAt = createdAt;
        this.address = address;
        this.note = note;
    }


    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public long getMerchantId() { return merchantId; }
    public void setMerchantId(long merchantId) { this.merchantId = merchantId; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }


    public String getStatusText() {
        switch (status) {
            case STATUS_PENDING: return "待确认";
            case STATUS_CONFIRMED: return "已确认";
            case STATUS_DELIVERING: return "配送中";
            case STATUS_COMPLETED: return "已完成";
            case STATUS_CANCELLED: return "已取消";
            default: return status;
        }
    }
}
