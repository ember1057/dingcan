package com.example.dingcan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.db.OrderDao;
import com.example.dingcan.model.Order;
import com.example.dingcan.model.OrderItem;
import com.example.dingcan.utils.PriceFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Order> orders;
    private Map<Long, String> summaryCache; // 预计算的菜品摘要
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
        void onCancelOrder(Order order);
        void onConfirmOrder(Order order);
        void onDeleteOrder(Order order);
    }

    public OrderAdapter() {
        this.orders = new ArrayList<>();
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        // 预计算菜品摘要，避免 onBindViewHolder 中查DB
        summaryCache = new HashMap<>();
        if (orders != null) {
            OrderDao orderDao = new OrderDao();
            for (Order order : orders) {
                List<OrderItem> items = orderDao.getOrderItems(order.getId());
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(3, items.size()); i++) {
                    if (i > 0) sb.append("、");
                    sb.append(items.get(i).getDishName()).append("x").append(items.get(i).getQuantity());
                }
                if (items.size() > 3) sb.append("等").append(items.size()).append("件");
                summaryCache.put(order.getId(), sb.toString());
            }
        }
        notifyDataSetChanged();
    }

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvMerchant.setText(order.getMerchantName());
        holder.tvStatus.setText(order.getStatusText());
        holder.tvPrice.setText(PriceFormatter.format(order.getTotalPrice()));
        holder.tvTime.setText(order.getCreatedAt());

        String status = order.getStatus();
        if (status == null) status = Order.STATUS_PENDING;
        switch (status) {
            case Order.STATUS_PENDING:
                holder.tvStatus.setTextColor(0xFFFF9800);
                holder.layoutActions.setVisibility(View.VISIBLE);
                holder.btnDelete.setVisibility(View.GONE);
                holder.btnCancel.setOnClickListener(v -> {
                    if (listener != null) listener.onCancelOrder(order);
                });
                holder.btnConfirm.setOnClickListener(v -> {
                    if (listener != null) listener.onConfirmOrder(order);
                });
                break;
            case Order.STATUS_CONFIRMED:
            case Order.STATUS_DELIVERING:
                holder.tvStatus.setTextColor(0xFFFF5722);
                holder.layoutActions.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteOrder(order);
                });
                break;
            case Order.STATUS_COMPLETED:
                holder.tvStatus.setTextColor(0xFF4CAF50);
                holder.layoutActions.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteOrder(order);
                });
                break;
            case Order.STATUS_CANCELLED:
                holder.tvStatus.setTextColor(0xFFF44336);
                holder.layoutActions.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteOrder(order);
                });
                break;
            default:
                holder.tvStatus.setTextColor(0xFF757575);
                holder.layoutActions.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.GONE);
                break;
        }

        String summary = summaryCache.get(order.getId());
        holder.tvSummary.setText(summary != null ? summary : "");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(order);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMerchant, tvStatus, tvSummary, tvPrice, tvTime;
        View layoutActions;
        TextView btnCancel, btnConfirm, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvMerchant = itemView.findViewById(R.id.tv_order_merchant);
            tvStatus = itemView.findViewById(R.id.tv_order_status);
            tvSummary = itemView.findViewById(R.id.tv_order_summary);
            tvPrice = itemView.findViewById(R.id.tv_order_price);
            tvTime = itemView.findViewById(R.id.tv_order_time);
            layoutActions = itemView.findViewById(R.id.layout_pending_actions);
            btnCancel = itemView.findViewById(R.id.btn_order_cancel);
            btnConfirm = itemView.findViewById(R.id.btn_order_confirm);
            btnDelete = itemView.findViewById(R.id.btn_order_delete);
        }
    }
}
