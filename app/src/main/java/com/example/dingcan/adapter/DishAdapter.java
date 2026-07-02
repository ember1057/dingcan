package com.example.dingcan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.callback.OnDishClickListener;
import com.example.dingcan.model.Dish;
import com.example.dingcan.utils.ImageUtils;
import com.example.dingcan.utils.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

public class DishAdapter extends RecyclerView.Adapter<DishAdapter.ViewHolder> {

    private List<Dish> dishes;
    private OnDishClickListener listener;

    public DishAdapter() {
        this.dishes = new ArrayList<>();
    }

    public void setDishes(List<Dish> dishes) {
        this.dishes = dishes;
        notifyDataSetChanged();
    }

    public void setOnDishClickListener(OnDishClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dish, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Dish d = dishes.get(position);
        holder.tvName.setText(d.getName());
        holder.tvDishEmoji.setText(guessEmoji(d.getName()));
        holder.tvDesc.setText(d.getDescription());
        holder.tvPrice.setText(PriceFormatter.format(d.getPrice()));
        holder.tvSales.setText(String.valueOf(d.getMonthlySales()));
        holder.tvRating.setText(String.valueOf(d.getRating()));

        // 原价（划线价）
        if (d.getOriginalPrice() > 0 && d.getOriginalPrice() > d.getPrice()) {
            holder.tvOriginalPrice.setVisibility(View.VISIBLE);
            holder.tvOriginalPrice.setText(PriceFormatter.format(d.getOriginalPrice()));
            holder.tvOriginalPrice.getPaint().setStrikeThruText(true);
        } else {
            holder.tvOriginalPrice.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDishClick(d);
            }
        });

        holder.btnAddCart.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCart(d);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dishes.size();
    }

    private String guessEmoji(String name) {
        return ImageUtils.guessFoodEmoji(name);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDishEmoji, tvName, tvDesc, tvPrice, tvOriginalPrice,
                tvSales, tvRating;
        ImageButton btnAddCart;

        ViewHolder(View itemView) {
            super(itemView);
            tvDishEmoji = itemView.findViewById(R.id.tv_dish_emoji);
            tvName = itemView.findViewById(R.id.tv_dish_name);
            tvDesc = itemView.findViewById(R.id.tv_dish_desc);
            tvPrice = itemView.findViewById(R.id.tv_dish_price);
            tvOriginalPrice = itemView.findViewById(R.id.tv_dish_original_price);
            tvSales = itemView.findViewById(R.id.tv_dish_sales);
            tvRating = itemView.findViewById(R.id.tv_dish_rating);
            btnAddCart = itemView.findViewById(R.id.btn_add_cart);
        }
    }
}
