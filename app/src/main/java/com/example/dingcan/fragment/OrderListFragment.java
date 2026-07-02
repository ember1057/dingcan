package com.example.dingcan.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.dingcan.R;
import com.example.dingcan.activity.OrderDetailActivity;
import com.example.dingcan.adapter.OrderAdapter;
import com.example.dingcan.db.OrderDao;
import com.example.dingcan.model.Order;
import com.example.dingcan.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单列表Fragment：按时间倒序展示所有订单
 */
public class OrderListFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private OrderAdapter adapter;
    private OrderDao orderDao;
    private List<Order> allOrders;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orderDao = new OrderDao();

        recyclerView = view.findViewById(R.id.recycler_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        tvEmpty = view.findViewById(R.id.tv_empty_orders);

        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipe_refresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> {
            loadOrders();
            swipeRefresh.setRefreshing(false);
        });

        adapter = new OrderAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnOrderClickListener(new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(Order order) {
                Intent intent = new Intent(getActivity(), OrderDetailActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
                startActivity(intent);
            }

            @Override
            public void onCancelOrder(Order order) {
                new AlertDialog.Builder(getContext())
                        .setTitle("取消订单")
                        .setMessage("确定要取消「" + order.getMerchantName() + "」的订单吗？")
                        .setPositiveButton("确定取消", (d, w) -> {
                            new OrderDao().updateStatus(order.getId(), Order.STATUS_CANCELLED);
                            Toast.makeText(getContext(), "订单已取消", Toast.LENGTH_SHORT).show();
                            loadOrders();
                        })
                        .setNegativeButton("再想想", null)
                        .show();
            }

            @Override
            public void onConfirmOrder(Order order) {
                new AlertDialog.Builder(getContext())
                        .setTitle("确认支付")
                        .setMessage("确认支付 ¥" + order.getTotalPrice() + "？")
                        .setPositiveButton("确认支付", (d, w) -> {
                            new OrderDao().updateStatus(order.getId(), Order.STATUS_CONFIRMED);
                            Toast.makeText(getContext(), "支付成功", Toast.LENGTH_SHORT).show();
                            loadOrders();
                        })
                        .setNegativeButton("再想想", null)
                        .show();
            }

            @Override
            public void onDeleteOrder(Order order) {
                new AlertDialog.Builder(getContext())
                        .setTitle("删除订单")
                        .setMessage("确定删除「" + order.getMerchantName() + "」的订单吗？\n删除后不可恢复。")
                        .setPositiveButton("删除", (d, w) -> {
                            new OrderDao().deleteOrder(order.getId());
                            Toast.makeText(getContext(), "订单已删除", Toast.LENGTH_SHORT).show();
                            loadOrders();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });

        loadOrders();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isVisible()) return;
        if (allOrders != null) {
            loadOrders();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            loadOrders();
        }
    }

    private void loadOrders() {
        allOrders = orderDao.getAll();
        if (allOrders == null) allOrders = new ArrayList<>();

        adapter.setOrders(allOrders);

        if (allOrders.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
