package com.example.dingcan.manager;

import android.util.Log;

import com.example.dingcan.callback.OnCartChangeListener;
import com.example.dingcan.db.CartDao;
import com.example.dingcan.model.CartItem;
import com.example.dingcan.model.CartSection;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车管理器（单例）
 * 支持多商家共存，按商家分组管理
 */
public class CartManager {

    private static CartManager instance;

    // 用 Map 按商家分组存储：merchantId → List<CartItem>
    private final Map<Long, List<CartItem>> merchantCartMap;
    private OnCartChangeListener listener;

    private CartManager() {
        merchantCartMap = new LinkedHashMap<>(); // 保持插入顺序
    }

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void setOnCartChangeListener(OnCartChangeListener listener) {
        this.listener = listener;
    }

    private void notifyChange() {
        if (listener != null) {
            listener.onCartChanged(getItemCount());
        }
        saveToDb();
    }

    /**
     * 从数据库加载购物车数据（App启动时调用）
     */
    public void loadFromDb() {
        try {
            CartDao cartDao = new CartDao();
            List<CartItem> dbItems = cartDao.getAll();
            merchantCartMap.clear();
            for (CartItem item : dbItems) {
                List<CartItem> merchantItems = merchantCartMap.get(item.getMerchantId());
                if (merchantItems == null) {
                    merchantItems = new ArrayList<>();
                    merchantCartMap.put(item.getMerchantId(), merchantItems);
                }
                merchantItems.add(item);
            }
            if (!dbItems.isEmpty()) {
                notifyChange();
            }
        } catch (Exception e) {
            Log.w("CartManager", "无法从数据库加载购物车: " + e.getMessage());
        }
    }

    private void saveToDb() {
        try {
            CartDao cartDao = new CartDao();
            cartDao.clear();
            for (CartItem item : getCartItems()) {
                cartDao.add(item);
            }
        } catch (Exception e) {
            Log.w("CartManager", "无法保存购物车到数据库: " + e.getMessage());
        }
    }

    public void addItem(CartItem item) {
        List<CartItem> merchantItems = merchantCartMap.get(item.getMerchantId());
        if (merchantItems == null) {
            merchantItems = new ArrayList<>();
            merchantCartMap.put(item.getMerchantId(), merchantItems);
        }

        for (CartItem ci : merchantItems) {
            if (ci.getDishId() == item.getDishId()) {
                ci.setQuantity(ci.getQuantity() + item.getQuantity());
                notifyChange();
                return;
            }
        }
        merchantItems.add(item);
        notifyChange();
    }

    /**
     * 更新菜品数量，≤0 则删除
     */
    public void updateQuantity(long dishId, int quantity) {
        Iterator<Map.Entry<Long, List<CartItem>>> mapIter = merchantCartMap.entrySet().iterator();
        while (mapIter.hasNext()) {
            Map.Entry<Long, List<CartItem>> entry = mapIter.next();
            Iterator<CartItem> itemIter = entry.getValue().iterator();
            while (itemIter.hasNext()) {
                CartItem item = itemIter.next();
                if (item.getDishId() == dishId) {
                    if (quantity <= 0) {
                        itemIter.remove();
                        if (entry.getValue().isEmpty()) {
                            mapIter.remove();
                        }
                    } else {
                        item.setQuantity(quantity);
                    }
                    notifyChange();
                    return;
                }
            }
        }
    }

    public void removeItem(long dishId) {
        Iterator<Map.Entry<Long, List<CartItem>>> mapIter = merchantCartMap.entrySet().iterator();
        while (mapIter.hasNext()) {
            Map.Entry<Long, List<CartItem>> entry = mapIter.next();
            Iterator<CartItem> itemIter = entry.getValue().iterator();
            while (itemIter.hasNext()) {
                CartItem item = itemIter.next();
                if (item.getDishId() == dishId) {
                    itemIter.remove();
                    if (entry.getValue().isEmpty()) {
                        mapIter.remove();
                    }
                    notifyChange();
                    return;
                }
            }
        }
    }

    public void removeMerchant(long merchantId) {
        merchantCartMap.remove(merchantId);
        notifyChange();
    }

    public void clearCart() {
        merchantCartMap.clear();
        notifyChange();
    }

    public List<CartItem> getCartItems() {
        List<CartItem> all = new ArrayList<>();
        for (List<CartItem> items : merchantCartMap.values()) {
            all.addAll(items);
        }
        return all;
    }

    public List<Long> getMerchantIds() {
        return new ArrayList<>(merchantCartMap.keySet());
    }

    public int getMerchantCount() {
        return merchantCartMap.size();
    }

    public int getItemCount() {
        int count = 0;
        for (List<CartItem> items : merchantCartMap.values()) {
            for (CartItem item : items) {
                count += item.getQuantity();
            }
        }
        return count;
    }

    public double getTotalPrice() {
        double total = 0;
        for (List<CartItem> items : merchantCartMap.values()) {
            for (CartItem item : items) {
                total += item.getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    /**
     * 获取按商家分组的 Section 列表（供 Adapter 使用）
     */
    public List<CartSection> getCartSections() {
        List<CartSection> sections = new ArrayList<>();
        for (Map.Entry<Long, List<CartItem>> entry : merchantCartMap.entrySet()) {
            List<CartItem> items = entry.getValue();
            if (items.isEmpty()) continue;

            CartItem first = items.get(0);
            int count = 0;
            for (CartItem ci : items) count += ci.getQuantity();

            sections.add(CartSection.createHeader(
                    entry.getKey(), first.getMerchantName(), count));
            for (CartItem item : items) {
                sections.add(CartSection.createItem(item));
            }
        }
        return sections;
    }

    public boolean isEmpty() {
        return merchantCartMap.isEmpty();
    }
}
