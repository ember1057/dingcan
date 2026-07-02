package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 菜品实体类（含营养字段）
 */
public class Dish implements Serializable {
    private long id;
    private String name;
    private double price;
    private double originalPrice;
    private String imageResId;
    private String description;
    private long merchantId;
    private long categoryId;
    private int monthlySales;
    private double rating;
    private int isRecommended;
    private int calories;       // 卡路里(kcal)
    private double protein;     // 蛋白质(g)
    private double fat;         // 脂肪(g)
    private double carbs;       // 碳水(g)

    public Dish() {}

    public Dish(long id, String name, double price, double originalPrice, String imageResId,
                String description, long merchantId, long categoryId, int monthlySales,
                double rating, int isRecommended, int calories, double protein,
                double fat, double carbs) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.originalPrice = originalPrice;
        this.imageResId = imageResId;
        this.description = description;
        this.merchantId = merchantId;
        this.categoryId = categoryId;
        this.monthlySales = monthlySales;
        this.rating = rating;
        this.isRecommended = isRecommended;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public String getImageResId() { return imageResId; }
    public void setImageResId(String imageResId) { this.imageResId = imageResId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getMerchantId() { return merchantId; }
    public void setMerchantId(long merchantId) { this.merchantId = merchantId; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public int getMonthlySales() { return monthlySales; }
    public void setMonthlySales(int monthlySales) { this.monthlySales = monthlySales; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public void setIsRecommended(int isRecommended) { this.isRecommended = isRecommended; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }

    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }

    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
}
