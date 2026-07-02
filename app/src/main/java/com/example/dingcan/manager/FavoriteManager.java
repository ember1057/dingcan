package com.example.dingcan.manager;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 收藏管理器 — 管理用户收藏的菜品ID
 */
public class FavoriteManager {

    private static final String PREF_NAME = "favorites_prefs";
    private static final String KEY_FAVORITES = "favorite_dish_ids";

    private static FavoriteManager instance;
    private SharedPreferences prefs;
    private Set<String> favorites;

    private FavoriteManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        favorites = new HashSet<>(
                prefs.getStringSet(KEY_FAVORITES, new HashSet<>()));
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new FavoriteManager(context);
        }
    }

    public static FavoriteManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("FavoriteManager not initialized");
        }
        return instance;
    }

    public boolean isFavorite(long dishId) {
        return favorites.contains(String.valueOf(dishId));
    }

    public void toggle(long dishId) {
        String id = String.valueOf(dishId);
        if (favorites.contains(id)) {
            favorites.remove(id);
        } else {
            favorites.add(id);
        }
        prefs.edit().putStringSet(KEY_FAVORITES, new HashSet<>(favorites)).apply();
    }

    public List<Long> getFavoriteIds() {
        List<Long> ids = new ArrayList<>();
        for (String s : favorites) {
            ids.add(Long.parseLong(s));
        }
        return ids;
    }
}
