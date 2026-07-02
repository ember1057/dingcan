package com.example.dingcan.manager;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * 优惠券管理器 — 领取、持有、使用优惠券（持久化到 SharedPreferences）
 */
public class CouponManager {

    private static final String PREF_NAME = "coupon_prefs";
    private static final String KEY_OWNED = "coupon_owned";
    private static final String KEY_USED = "coupon_used";

    public static class Coupon {
        public String id;
        public String title;
        public String desc;
        public double threshold;
        public double discount;
        public boolean owned;   // 是否已领取
        public boolean used;    // 是否已使用

        public Coupon(String id, String title, String desc, double threshold, double discount) {
            this.id = id;
            this.title = title;
            this.desc = desc;
            this.threshold = threshold;
            this.discount = discount;
        }
    }

    private static CouponManager instance;
    private List<Coupon> allCoupons;
    private Coupon selectedCoupon;
    private SharedPreferences prefs;

    private CouponManager() {
        allCoupons = new ArrayList<>();
        // 默认可领取的券
        add("c1", "满30减5元", "满30元可用", 30, 5, false);
        add("c2", "满50减10元", "满50元可用", 50, 10, false);
        add("c3", "新人立减8元", "无门槛", 0, 8, false);
        add("c4", "满80减20元", "满80元可用", 80, 20, false);
        // 新人券(c3)默认已领取
        for (Coupon c : allCoupons) {
            if ("c3".equals(c.id)) { c.owned = true; break; }
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new CouponManager();
            instance.prefs = context.getApplicationContext()
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            instance.loadFromPrefs();
        }
    }

    private void add(String id, String t, String d, double th, double dis, boolean owned) {
        Coupon c = new Coupon(id, t, d, th, dis);
        c.owned = owned;
        allCoupons.add(c);
    }

    public static CouponManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("CouponManager not initialized. Call init() first.");
        }
        return instance;
    }

    public List<Coupon> getAll() { return allCoupons; }

    public List<Coupon> getOwned() {
        List<Coupon> list = new ArrayList<>();
        for (Coupon c : allCoupons) { if (c.owned && !c.used) list.add(c); }
        return list;
    }

    public List<Coupon> getClaimable() {
        List<Coupon> list = new ArrayList<>();
        for (Coupon c : allCoupons) { if (!c.owned) list.add(c); }
        return list;
    }

    public List<Coupon> getAvailable(double orderTotal) {
        List<Coupon> list = new ArrayList<>();
        for (Coupon c : allCoupons) {
            if (c.owned && !c.used && orderTotal >= c.threshold) list.add(c);
        }
        return list;
    }

    public Coupon getSelected() { return selectedCoupon; }

    public double getDiscountAmount(double orderTotal) {
        if (selectedCoupon == null || selectedCoupon.used) return 0;
        if (orderTotal >= selectedCoupon.threshold) return selectedCoupon.discount;
        return 0;
    }

    public boolean claim(String id) {
        for (Coupon c : allCoupons) {
            if (c.id.equals(id) && !c.owned) {
                c.owned = true;
                saveToPrefs();
                return true;
            }
        }
        return false;
    }

    public void select(Coupon c) {
        if (c != null && c.owned && !c.used) {
            this.selectedCoupon = c;
        }
    }

    public void clearSelection() { this.selectedCoupon = null; }

    /** 标记已使用（下单后调用） */
    public void markUsed() {
        if (selectedCoupon != null) {
            selectedCoupon.used = true;
            saveToPrefs();
            selectedCoupon = null;
        }
    }

    private void loadFromPrefs() {
        if (prefs == null) return;
        String ownedStr = prefs.getString(KEY_OWNED, "");
        String usedStr = prefs.getString(KEY_USED, "");
        for (Coupon c : allCoupons) {
            if (ownedStr.contains(c.id)) c.owned = true;
            if (usedStr.contains(c.id)) c.used = true;
        }
    }

    private void saveToPrefs() {
        if (prefs == null) return;
        StringBuilder owned = new StringBuilder();
        StringBuilder used = new StringBuilder();
        for (Coupon c : allCoupons) {
            if (c.owned) owned.append(c.id).append(",");
            if (c.used) used.append(c.id).append(",");
        }
        prefs.edit()
                .putString(KEY_OWNED, owned.toString())
                .putString(KEY_USED, used.toString())
                .apply();
    }
}
