package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 购物车分组数据（用于Adapter展示）
 * 每个section可以是商家头部或菜品条目
 */
public class CartSection implements Serializable {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private int type;          // TYPE_HEADER 或 TYPE_ITEM
    private long merchantId;
    private String merchantName;
    private CartItem cartItem; // 仅 TYPE_ITEM 时有效
    private int itemCount;     // 该商家下的菜品数量（仅 TYPE_HEADER 时有效）

    public static CartSection createHeader(long merchantId, String merchantName, int itemCount) {
        CartSection section = new CartSection();
        section.type = TYPE_HEADER;
        section.merchantId = merchantId;
        section.merchantName = merchantName;
        section.itemCount = itemCount;
        return section;
    }

    public static CartSection createItem(CartItem item) {
        CartSection section = new CartSection();
        section.type = TYPE_ITEM;
        section.merchantId = item.getMerchantId();
        section.merchantName = item.getMerchantName();
        section.cartItem = item;
        return section;
    }

    public int getType() { return type; }
    public long getMerchantId() { return merchantId; }
    public String getMerchantName() { return merchantName; }
    public CartItem getCartItem() { return cartItem; }
    public int getItemCount() { return itemCount; }

    public boolean isHeader() { return type == TYPE_HEADER; }
    public boolean isItem() { return type == TYPE_ITEM; }
}
