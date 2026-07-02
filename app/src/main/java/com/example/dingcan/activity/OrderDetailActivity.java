package com.example.dingcan.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.adapter.OrderDetailAdapter;
import com.example.dingcan.db.DishDao;
import com.example.dingcan.db.OrderDao;
import com.example.dingcan.model.Dish;
import com.example.dingcan.model.Order;
import com.example.dingcan.model.OrderItem;
import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.PriceFormatter;

import java.util.List;

/**
 * 订单详情Activity：展示订单状态、菜品、金额（待确认订单可取消）
 */
public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvStatus, tvOrderNumber, tvMerchant, tvAddress, tvTime, tvNote;
    private TextView tvFoodTotal, tvDelivery, tvTotal;
    private RecyclerView recyclerView;
    private List<OrderItem> currentItems;
    private long currentOrderId;
    private String currentStatus;
    private View layoutPendingActions;
    private Button btnCancel, btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        currentOrderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        if (currentOrderId == -1) {
            finish();
            return;
        }

        initViews();
        loadOrder(currentOrderId);

        findViewById(R.id.btn_nutrition).setOnClickListener(v -> showNutritionDialog());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        tvStatus = findViewById(R.id.tv_order_status_big);
        tvOrderNumber = findViewById(R.id.tv_order_number);
        tvMerchant = findViewById(R.id.tv_od_merchant);
        tvAddress = findViewById(R.id.tv_od_address);
        tvTime = findViewById(R.id.tv_od_time);
        tvNote = findViewById(R.id.tv_od_note);
        tvFoodTotal = findViewById(R.id.tv_od_food_total);
        tvDelivery = findViewById(R.id.tv_od_delivery);
        tvTotal = findViewById(R.id.tv_od_total);

        recyclerView = findViewById(R.id.recycler_order_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 待确认操作按钮
        layoutPendingActions = findViewById(R.id.layout_pending_actions);
        btnCancel = findViewById(R.id.btn_cancel_order);
        btnConfirm = findViewById(R.id.btn_confirm_pay);

        btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("取消订单")
                    .setMessage("确定要取消这个订单吗？")
                    .setPositiveButton("确定取消", (d, w) -> {
                        new OrderDao().updateStatus(currentOrderId, Order.STATUS_CANCELLED);
                        Toast.makeText(this, "订单已取消", Toast.LENGTH_SHORT).show();
                        currentStatus = Order.STATUS_CANCELLED;
                        layoutPendingActions.setVisibility(View.GONE);
                        tvStatus.setText("已取消");
                    })
                    .setNegativeButton("再想想", null)
                    .show();
        });

        btnConfirm.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("确认支付")
                    .setMessage("确认支付此订单？")
                    .setPositiveButton("确认支付", (d, w) -> {
                        new OrderDao().updateStatus(currentOrderId, Order.STATUS_CONFIRMED);
                        Toast.makeText(this, "支付成功", Toast.LENGTH_SHORT).show();
                        currentStatus = Order.STATUS_CONFIRMED;
                        layoutPendingActions.setVisibility(View.GONE);
                        tvStatus.setText("已确认");
                    })
                    .setNegativeButton("再想想", null)
                    .show();
        });
    }

    private void loadOrder(long orderId) {
        OrderDao orderDao = new OrderDao();
        Order order = orderDao.getById(orderId);
        if (order == null) {
            Toast.makeText(this, "订单不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentStatus = order.getStatus();

        layoutPendingActions.setVisibility(Order.STATUS_PENDING.equals(currentStatus) ? View.VISIBLE : View.GONE);

        tvStatus.setText(order.getStatusText());
        tvOrderNumber.setText("订单号: " + order.getOrderNumber());
        tvMerchant.setText(order.getMerchantName());
        tvAddress.setText("📍 " + (order.getAddress() != null ? order.getAddress() : ""));
        tvTime.setText("下单时间: " + order.getCreatedAt());

        String note = order.getNote();
        if (note != null && !note.isEmpty()) {
            tvNote.setText("📝 备注：" + note);
            tvNote.setVisibility(View.VISIBLE);
        }

        currentItems = orderDao.getOrderItems(orderId);
        OrderDetailAdapter adapter = new OrderDetailAdapter(currentItems);
        recyclerView.setAdapter(adapter);

        double foodTotal = 0;
        if (currentItems != null) {
            for (OrderItem oi : currentItems) {
                foodTotal += oi.getPrice() * oi.getQuantity();
            }
        }
        tvFoodTotal.setText(PriceFormatter.format(foodTotal));
        tvDelivery.setText(PriceFormatter.format(order.getDeliveryFee()));
        tvTotal.setText(PriceFormatter.format(order.getTotalPrice()));
    }

    private void showNutritionDialog() {
        if (currentItems == null || currentItems.isEmpty()) return;

        DishDao dishDao = new DishDao();
        int totalCalories = 0;
        double totalProtein = 0, totalFat = 0, totalCarbs = 0;

        for (OrderItem item : currentItems) {
            Dish dish = dishDao.getById(item.getDishId());
            if (dish != null) {
                totalCalories += dish.getCalories() * item.getQuantity();
                totalProtein += dish.getProtein() * item.getQuantity();
                totalFat += dish.getFat() * item.getQuantity();
                totalCarbs += dish.getCarbs() * item.getQuantity();
            }
        }

        String msg = "🔥 总热量: " + totalCalories + " kcal\n"
                + "💪 总蛋白质: " + String.format("%.1f", totalProtein) + " g\n"
                + "🧈 总脂肪: " + String.format("%.1f", totalFat) + " g\n"
                + "🍚 总碳水: " + String.format("%.1f", totalCarbs) + " g\n\n"
                + "📋 共 " + currentItems.size() + " 种菜品";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("🥗 营养分析")
                .setMessage(msg)
                .setPositiveButton("知道了", null)
                .show();
    }
}
