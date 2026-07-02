package com.example.dingcan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.adapter.CartAdapter;
import com.example.dingcan.manager.AddressManager;
import com.example.dingcan.manager.CartManager;
import com.example.dingcan.model.CartSection;
import com.example.dingcan.utils.PriceFormatter;

import java.util.List;

/**
 * 购物车Activity（多商家分组模式）
 */
public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvTotalPrice, tvMerchantInfo, tvClearAll, tvCartAddress;
    private LinearLayout layoutEmptyCart, layoutCheckoutBar;
    private Button btnCheckout;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        loadCart();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_cart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvMerchantInfo = findViewById(R.id.tv_merchant_info);
        tvClearAll = findViewById(R.id.tv_clear_all);
        layoutEmptyCart = findViewById(R.id.layout_empty_cart);
        layoutCheckoutBar = findViewById(R.id.layout_checkout_bar);
        btnCheckout = findViewById(R.id.btn_checkout);

        tvCartAddress = findViewById(R.id.tv_cart_address);
        findViewById(R.id.layout_cart_address).setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, AddressActivity.class));
        });

        tvClearAll.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("清空购物车")
                    .setMessage("确定要清空所有商家的全部菜品吗？")
                    .setPositiveButton("确定", (dialog, which) -> {
                        CartManager.getInstance().clearCart();
                        loadCart();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        // 去结算（所有商家一起结算）
        btnCheckout.setOnClickListener(v -> {
            if (CartManager.getInstance().isEmpty()) return;
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void loadCart() {
        if (CartManager.getInstance().isEmpty()) {
            showEmptyState();
            return;
        }

        recyclerView.setVisibility(View.VISIBLE);
        layoutEmptyCart.setVisibility(View.GONE);
        layoutCheckoutBar.setVisibility(View.VISIBLE);

        List<CartSection> sections = CartManager.getInstance().getCartSections();

        adapter = new CartAdapter();
        adapter.setSections(sections);
        adapter.setOnCartActionListener(new CartAdapter.OnCartActionListener() {
            @Override
            public void onQuantityChanged(long dishId, int newQuantity) {
                CartManager.getInstance().updateQuantity(dishId, newQuantity);
                loadCart();
            }

            @Override
            public void onDeleteMerchant(long merchantId, String merchantName) {
                new AlertDialog.Builder(CartActivity.this)
                        .setTitle("删除商家菜品")
                        .setMessage("确定删除「" + merchantName + "」的全部菜品吗？")
                        .setPositiveButton("确定", (dialog, which) -> {
                            CartManager.getInstance().removeMerchant(merchantId);
                            loadCart();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);

        updateFooter();
    }

    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        layoutEmptyCart.setVisibility(View.VISIBLE);
        layoutCheckoutBar.setVisibility(View.GONE);
    }

    private void updateFooter() {
        int merchantCount = CartManager.getInstance().getMerchantCount();
        int itemCount = CartManager.getInstance().getItemCount();
        double totalPrice = CartManager.getInstance().getTotalPrice();

        tvMerchantInfo.setText(merchantCount + "个商家 · " + itemCount + "件商品");
        tvTotalPrice.setText("合计: " + PriceFormatter.format(totalPrice));

        tvCartAddress.setText(AddressManager.getInstance().getDefaultAddressText());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }
}
