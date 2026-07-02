package com.example.dingcan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.model.CartSection;
import com.example.dingcan.utils.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * 购物车适配器（支持多商家分组：头部+菜品条目）
 */
public class CartAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = CartSection.TYPE_HEADER;
    private static final int TYPE_ITEM = CartSection.TYPE_ITEM;

    private List<CartSection> sections;
    private OnCartActionListener listener;

    public interface OnCartActionListener {
        void onQuantityChanged(long dishId, int newQuantity);
        void onDeleteMerchant(long merchantId, String merchantName);
    }

    public CartAdapter() {
        this.sections = new ArrayList<>();
    }

    public void setSections(List<CartSection> sections) {
        this.sections = sections;
        notifyDataSetChanged();
    }

    public void setOnCartActionListener(OnCartActionListener listener) {
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return sections.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(
                    R.layout.item_cart_merchant_header, parent, false));
        } else {
            return new ItemViewHolder(inflater.inflate(
                    R.layout.item_cart, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        CartSection section = sections.get(position);

        if (holder instanceof HeaderViewHolder) {
            bindHeader((HeaderViewHolder) holder, section);
        } else if (holder instanceof ItemViewHolder) {
            bindItem((ItemViewHolder) holder, section);
        }
    }

    private void bindHeader(HeaderViewHolder holder, CartSection section) {
        holder.tvName.setText(section.getMerchantName());
        holder.tvCount.setText(section.getItemCount() + "件");
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteMerchant(section.getMerchantId(), section.getMerchantName());
            }
        });
    }

    private void bindItem(ItemViewHolder holder, CartSection section) {
        if (section.getCartItem() == null) return;
        holder.tvName.setText(section.getCartItem().getDishName());
        holder.tvPrice.setText(PriceFormatter.format(section.getCartItem().getPrice()));
        holder.tvQuantity.setText(String.valueOf(section.getCartItem().getQuantity()));

        holder.btnMinus.setOnClickListener(v -> {
            int newQty = section.getCartItem().getQuantity() - 1;
            if (listener != null) {
                listener.onQuantityChanged(section.getCartItem().getDishId(), newQty);
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            int newQty = section.getCartItem().getQuantity() + 1;
            if (listener != null) {
                listener.onQuantityChanged(section.getCartItem().getDishId(), newQty);
            }
        });
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    // ======= ViewHolder =======

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCount;
        ImageButton btnDelete;

        HeaderViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_merchant_name);
            tvCount = itemView.findViewById(R.id.tv_item_count);
            btnDelete = itemView.findViewById(R.id.btn_delete_merchant);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQuantity;
        ImageButton btnMinus, btnPlus;

        ItemViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_cart_dish_name);
            tvPrice = itemView.findViewById(R.id.tv_cart_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnMinus = itemView.findViewById(R.id.btn_minus);
            btnPlus = itemView.findViewById(R.id.btn_plus);
        }
    }
}
