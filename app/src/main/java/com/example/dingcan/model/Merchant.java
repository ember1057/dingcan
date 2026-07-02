package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 商家实体类
 */
public class Merchant implements Serializable {
    private long id;
    private String name;
    private String logoResId;
    private double rating;
    private int monthlySales;
    private double minPrice;
    private double deliveryFee;
    private String deliveryTime;
    private String distance;
    private String announcement;
    private int isOpen;
    private String categoryTag;
    private String bannerResId;

    public Merchant() {}

    public Merchant(long id, String name, String logoResId, double rating, int monthlySales,
                    double minPrice, double deliveryFee, String deliveryTime, String distance,
                    String announcement, int isOpen, String categoryTag, String bannerResId) {
        this.id = id;
        this.name = name;
        this.logoResId = logoResId;
        this.rating = rating;
        this.monthlySales = monthlySales;
        this.minPrice = minPrice;
        this.deliveryFee = deliveryFee;
        this.deliveryTime = deliveryTime;
        this.distance = distance;
        this.announcement = announcement;
        this.isOpen = isOpen;
        this.categoryTag = categoryTag;
        this.bannerResId = bannerResId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLogoResId() { return logoResId; }
    public void setLogoResId(String logoResId) { this.logoResId = logoResId; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getMonthlySales() { return monthlySales; }
    public void setMonthlySales(int monthlySales) { this.monthlySales = monthlySales; }

    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = minPrice; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public String getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getDistance() { return distance; }
    public void setDistance(String distance) { this.distance = distance; }

    public String getAnnouncement() { return announcement; }
    public void setAnnouncement(String announcement) { this.announcement = announcement; }

    public void setIsOpen(int isOpen) { this.isOpen = isOpen; }

    public String getCategoryTag() { return categoryTag; }
    public void setCategoryTag(String categoryTag) { this.categoryTag = categoryTag; }

    public String getBannerResId() { return bannerResId; }
    public void setBannerResId(String bannerResId) { this.bannerResId = bannerResId; }
}
