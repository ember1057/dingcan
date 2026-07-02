package com.example.dingcan.callback;

import com.example.dingcan.model.Dish;

public interface OnDishClickListener {
    void onDishClick(Dish dish);
    void onAddToCart(Dish dish);
}
