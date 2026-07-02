package com.example.dingcan.manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 地址管理器 — 管理收货地址列表和默认地址
 * 数据存储到 SharedPreferences
 */
public class AddressManager {

    private static final String PREF_NAME = "address_prefs";
    private static final String KEY_ADDRESSES = "address_list";
    private static final String KEY_DEFAULT_INDEX = "default_index";

    private static AddressManager instance;
    private SharedPreferences prefs;

    private List<Address> addressList;
    private int defaultIndex;

    private AddressManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadFromPrefs();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new AddressManager(context);
        }
    }

    public static AddressManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AddressManager not initialized");
        }
        return instance;
    }

    public static class Address {
        public String id;       // 唯一标识（时间戳）
        public String title;    // 标签（家/公司/学校）
        public String detail;   // 详细地址
        public String contact;  // 联系人
        public String phone;    // 电话

        public Address() {}

        public Address(String id, String title, String detail, String contact, String phone) {
            this.id = id;
            this.title = title;
            this.detail = detail;
            this.contact = contact;
            this.phone = phone;
        }
    }

    public List<Address> getAddressList() {
        return addressList;
    }

    public Address getDefault() {
        if (addressList.isEmpty()) return null;
        if (defaultIndex >= 0 && defaultIndex < addressList.size()) {
            return addressList.get(defaultIndex);
        }
        return addressList.get(0);
    }

    public String getDefaultAddressText() {
        Address addr = getDefault();
        if (addr == null) return "请添加收货地址";
        return addr.detail;
    }

    public int getDefaultIndex() {
        return addressList.isEmpty() ? -1 : Math.max(0, Math.min(defaultIndex, addressList.size() - 1));
    }

    public boolean isEmpty() {
        return addressList.isEmpty();
    }

    public void addAddress(String title, String detail, String contact, String phone) {
        // 使用纳秒 + 随机数避免 ID 碰撞
        String id = System.nanoTime() + "_" + (int)(Math.random() * 10000);
        addressList.add(new Address(id, title, detail, contact, phone));
        saveToPrefs();
    }

    public void updateAddress(String id, String title, String detail, String contact, String phone) {
        for (Address addr : addressList) {
            if (addr.id.equals(id)) {
                addr.title = title;
                addr.detail = detail;
                addr.contact = contact;
                addr.phone = phone;
                break;
            }
        }
        saveToPrefs();
    }

    public void deleteAddress(String id) {
        Address removed = null;
        for (Address addr : addressList) {
            if (addr.id.equals(id)) {
                removed = addr;
                break;
            }
        }
        if (removed != null) {
            addressList.remove(removed);
            if (defaultIndex >= addressList.size()) {
                defaultIndex = addressList.size() - 1;
            }
        }
        saveToPrefs();
    }

    public void setDefault(int index) {
        if (index >= 0 && index < addressList.size()) {
            defaultIndex = index;
            saveToPrefs();
        }
    }

    private void loadFromPrefs() {
        addressList = new ArrayList<>();
        try {
            String json = prefs.getString(KEY_ADDRESSES, "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Address addr = new Address();
                addr.id = obj.optString("id");
                addr.title = obj.optString("title");
                addr.detail = obj.optString("detail");
                addr.contact = obj.optString("contact");
                addr.phone = obj.optString("phone");
                addressList.add(addr);
            }
        } catch (Exception e) {
            Log.e("AddressManager", "加载地址失败", e);
            addressList = new ArrayList<>();
        }
        defaultIndex = prefs.getInt(KEY_DEFAULT_INDEX, 0);
    }

    private void saveToPrefs() {
        try {
            JSONArray arr = new JSONArray();
            for (Address addr : addressList) {
                JSONObject obj = new JSONObject();
                obj.put("id", addr.id);
                obj.put("title", addr.title);
                obj.put("detail", addr.detail);
                obj.put("contact", addr.contact);
                obj.put("phone", addr.phone);
                arr.put(obj);
            }
            prefs.edit()
                    .putString(KEY_ADDRESSES, arr.toString())
                    .putInt(KEY_DEFAULT_INDEX, defaultIndex)
                    .apply();
        } catch (Exception e) {
            Log.e("AddressManager", "保存地址失败", e);
        }
    }
}
