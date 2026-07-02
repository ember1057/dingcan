package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 菜品分类实体类
 */
public class Category implements Serializable {
    private long id;
    private String name;
    private long merchantId;
    private int sortOrder;

    public Category() {}

    public Category(long id, String name, long merchantId, int sortOrder) {
        this.id = id;
        this.name = name;
        this.merchantId = merchantId;
        this.sortOrder = sortOrder;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getMerchantId() { return merchantId; }
    public void setMerchantId(long merchantId) { this.merchantId = merchantId; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
