package com.example.dingcan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.callback.OnMerchantClickListener;
import com.example.dingcan.model.Merchant;
import com.example.dingcan.utils.PriceFormatter;

import java.util.ArrayList;
import java.util.List;

public class MerchantAdapter extends RecyclerView.Adapter<MerchantAdapter.ViewHolder> {

    private List<Merchant> merchants;
    private OnMerchantClickListener listener;

    public MerchantAdapter() {
        this.merchants = new ArrayList<>();
    }

    public void setMerchants(List<Merchant> merchants) {
        this.merchants = merchants;
        notifyDataSetChanged();
    }

    public void setOnMerchantClickListener(OnMerchantClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_merchant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Merchant m = merchants.get(position);
        holder.tvName.setText(m.getName());
        holder.tvRatingBadge.setText("★" + m.getRating());
        holder.tvRating.setText("★ " + m.getRating());
        holder.tvSales.setText(String.valueOf(m.getMonthlySales()));
        holder.tvCategoryTag.setText(m.getCategoryTag());
        holder.tvMinPrice.setText("起送" + PriceFormatter.format(m.getMinPrice()));
        holder.tvDeliveryFee.setText(m.getDeliveryFee() == 0 ? "免配送费" :
                "配送" + PriceFormatter.format(m.getDeliveryFee()));
        holder.tvDeliveryTime.setText(m.getDeliveryTime());
        holder.tvDistance.setText(m.getDistance());
        holder.tvAnnouncement.setText(m.getAnnouncement());

        // Logo文字（取商家名首字）
        String name = m.getName();
        holder.tvLogoText.setText(name != null && !name.isEmpty() ? name.substring(0, 1) : "店");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMerchantClick(m);
            }
        });
    }

    @Override
    public int getItemCount() {
        return merchants.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLogoText, tvRatingBadge, tvName, tvCategoryTag, tvRating, tvSales,
                tvMinPrice, tvDeliveryFee, tvDeliveryTime, tvDistance, tvAnnouncement;

        ViewHolder(View itemView) {
            super(itemView);
            tvLogoText = itemView.findViewById(R.id.tv_logo_text);
            tvRatingBadge = itemView.findViewById(R.id.tv_rating_badge);
            tvName = itemView.findViewById(R.id.tv_name);
            tvCategoryTag = itemView.findViewById(R.id.tv_category_tag);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvSales = itemView.findViewById(R.id.tv_sales);
            tvMinPrice = itemView.findViewById(R.id.tv_min_price);
            tvDeliveryFee = itemView.findViewById(R.id.tv_delivery_fee);
            tvDeliveryTime = itemView.findViewById(R.id.tv_delivery_time);
            tvDistance = itemView.findViewById(R.id.tv_distance);
            tvAnnouncement = itemView.findViewById(R.id.tv_announcement);
        }
    }
}
