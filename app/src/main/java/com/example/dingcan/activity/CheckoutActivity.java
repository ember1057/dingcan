package com.example.dingcan.activity;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.adapter.OrderDetailAdapter;
import com.example.dingcan.db.MerchantDao;
import com.example.dingcan.db.OrderDao;
import com.example.dingcan.manager.AddressManager;
import com.example.dingcan.manager.CartManager;
import com.example.dingcan.manager.CouponManager;
import com.example.dingcan.model.CartItem;
import com.example.dingcan.model.Merchant;
import com.example.dingcan.model.Order;
import com.example.dingcan.model.OrderItem;
import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.PriceFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 结算下单Activity：确认地址、菜品、金额，提交订单
 */
public class CheckoutActivity extends AppCompatActivity {

    private TextView tvAddress, tvFoodTotal, tvDeliveryFee, tvTotalPay;
    private EditText etNote;
    private RecyclerView recyclerView;
    private Button btnSubmit;
    private TextView tvCoupon, tvPayment;
    private OrderDetailAdapter adapter;

    private List<CartItem> cartItems;
    private double foodTotal, deliveryFee, finalTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        loadCheckoutData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvAddress.setText(AddressManager.getInstance().getDefaultAddressText());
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
        tvAddress = findViewById(R.id.tv_address);
        tvFoodTotal = findViewById(R.id.tv_food_total);
        tvDeliveryFee = findViewById(R.id.tv_delivery_fee);
        tvTotalPay = findViewById(R.id.tv_total_pay);
        etNote = findViewById(R.id.et_note);
        btnSubmit = findViewById(R.id.btn_submit_order);

        recyclerView = findViewById(R.id.recycler_checkout_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tvCoupon = findViewById(R.id.tv_coupon_selected);
        tvPayment = findViewById(R.id.tv_payment_method);

        findViewById(R.id.layout_payment).setOnClickListener(v -> {
            String[] methods = {"在线支付", "微信支付", "支付宝", "货到付款"};
            new AlertDialog.Builder(this)
                    .setTitle("选择支付方式")
                    .setItems(methods, (dialog, which) -> {
                        tvPayment.setText(methods[which]);
                        if (which == 3) {
                            tvPayment.setTextColor(0xFFFF9800);
                        } else {
                            tvPayment.setTextColor(0xFF4CAF50);
                        }
                    })
                    .show();
        });

        findViewById(R.id.layout_address).setOnClickListener(v -> {
            startActivity(new Intent(CheckoutActivity.this,
                    AddressActivity.class));
        });

        findViewById(R.id.layout_coupon).setOnClickListener(v -> showCouponDialog());

        btnSubmit.setOnClickListener(v -> submitOrder());
    }

    private void loadCheckoutData() {
        cartItems = CartManager.getInstance().getCartItems();
        if (cartItems == null || cartItems.isEmpty()) {
            Toast.makeText(this, "购物车为空", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvAddress.setText(AddressManager.getInstance().getDefaultAddressText());

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setDishId(ci.getDishId());
            oi.setDishName(ci.getDishName());
            oi.setPrice(ci.getPrice());
            oi.setQuantity(ci.getQuantity());
            orderItems.add(oi);
        }
        adapter = new OrderDetailAdapter(orderItems);
        recyclerView.setAdapter(adapter);

        foodTotal = CartManager.getInstance().getTotalPrice();
        // 从数据库获取各商家配送费，取最大值（或对多商家收最高配送费）
        deliveryFee = calculateDeliveryFee();

        double discount = CouponManager.getInstance().getDiscountAmount(foodTotal);
        CouponManager.Coupon selected = CouponManager.getInstance().getSelected();
        if (selected != null && discount > 0) {
            tvCoupon.setText(selected.title + "（-¥" + (int)discount + "）");
            tvCoupon.setTextColor(0xFF4CAF50);
        } else {
            tvCoupon.setText("未选择");
            tvCoupon.setTextColor(0xFFBDBDBD);
            CouponManager.getInstance().clearSelection();
        }

        tvFoodTotal.setText(PriceFormatter.format(foodTotal));
        tvDeliveryFee.setText(PriceFormatter.format(deliveryFee));
        finalTotal = Math.max(0, foodTotal + deliveryFee - discount);
        tvTotalPay.setText("实付: " + PriceFormatter.format(finalTotal));
    }

    private void showCouponDialog() {
        double total = CartManager.getInstance().getTotalPrice();
        List<CouponManager.Coupon> all = CouponManager.getInstance().getAll();

        String[] items = new String[all.size() + 1];
        items[0] = "不使用优惠券";
        for (int i = 0; i < all.size(); i++) {
            CouponManager.Coupon c = all.get(i);
            boolean canUse = c.owned && total >= c.threshold && !c.used;
            String status = !c.owned ? " [未领取]" : canUse ? " ✓" : " ✗不满足条件";
            items[i + 1] = c.title + "（" + c.desc + "）" + status;
        }

        new AlertDialog.Builder(this)
                .setTitle("选择优惠券")
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        CouponManager.getInstance().clearSelection();
                    } else {
                        CouponManager.Coupon c = all.get(which - 1);
                        if (c.owned && total >= c.threshold && !c.used) {
                            CouponManager.getInstance().select(c);
                        } else {
                            Toast.makeText(this, "该券不满足使用条件", Toast.LENGTH_SHORT).show();
                        }
                    }
                    loadCheckoutData();
                })
                .show();
    }

    /**
     * 根据购物车中的商家计算配送费（取最高配送费）
     */
    private double calculateDeliveryFee() {
        MerchantDao merchantDao = new MerchantDao();
        double maxFee = 0;
        List<Long> merchantIds = CartManager.getInstance().getMerchantIds();
        for (long mid : merchantIds) {
            Merchant m = merchantDao.getById(mid);
            if (m != null && m.getDeliveryFee() > maxFee) {
                maxFee = m.getDeliveryFee();
            }
        }
        return maxFee > 0 ? maxFee : 3.0; // 兜底默认 3 元
    }

    private void submitOrder() {
        if (cartItems.isEmpty()) return;

        new AlertDialog.Builder(this)
                .setTitle("确认支付")
                .setMessage("实付金额：" + PriceFormatter.format(finalTotal)
                        + "\n\n确认下单并支付？")
                .setPositiveButton("确认支付", (d, w) -> createOrder(Order.STATUS_CONFIRMED))
                .setNegativeButton("稍后支付", (d, w) -> createOrder(Order.STATUS_PENDING))
                .setNeutralButton("取消", null)
                .show();
    }

    private void createOrder(String status) {
        if (cartItems.isEmpty()) return;

        int merchantCount = CartManager.getInstance().getMerchantCount();
        String merchantName = merchantCount == 1
                ? cartItems.get(0).getMerchantName()
                : cartItems.get(0).getMerchantName() + " 等" + merchantCount + "个商家";

        Order order = new Order();
        order.setOrderNumber("DC" + System.currentTimeMillis());
        order.setMerchantId(cartItems.get(0).getMerchantId());
        order.setMerchantName(merchantName);
        order.setTotalPrice(finalTotal);
        order.setDeliveryFee(deliveryFee);
        order.setStatus(status);
        order.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date()));
        order.setAddress(tvAddress.getText().toString());
        order.setNote(etNote.getText().toString().trim());

        List<OrderItem> items = new ArrayList<>();
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem();
            oi.setDishId(ci.getDishId());
            oi.setDishName(ci.getDishName());
            oi.setPrice(ci.getPrice());
            oi.setQuantity(ci.getQuantity());
            items.add(oi);
        }

        OrderDao orderDao = new OrderDao();
        long orderId = orderDao.createOrder(order, items);

        CartManager.getInstance().clearCart();
        CouponManager.getInstance().markUsed();

        if (Order.STATUS_CONFIRMED.equals(status)) {
            new AlertDialog.Builder(CheckoutActivity.this)
                    .setTitle("支付成功 🎉")
                    .setMessage("订单已提交，商家正在准备中~")
                    .setPositiveButton("查看订单", (dialog, which) -> {
                        Intent intent = new Intent(CheckoutActivity.this,
                                OrderDetailActivity.class);
                        intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("返回首页", (dialog, which) -> finish())
                    .setCancelable(false)
                    .show();
        } else {
            Toast.makeText(this, "订单已保存，可在订单列表中确认或取消", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
