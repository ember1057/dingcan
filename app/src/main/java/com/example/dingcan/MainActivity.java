package com.example.dingcan;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.dingcan.db.DatabaseHelper;
import com.example.dingcan.fragment.HomeFragment;
import com.example.dingcan.fragment.OrderListFragment;
import com.example.dingcan.fragment.ProfileFragment;
import com.example.dingcan.manager.CartManager;
import com.example.dingcan.callback.OnCartChangeListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * 主Activity：承载BottomNavigationView + Fragment容器
 * 负责底部导航切换和全局购物车角标
 */
public class MainActivity extends AppCompatActivity
        implements BottomNavigationView.OnNavigationItemSelectedListener {

    private List<Fragment> fragments;
    private int currentTabIndex = -1; // 初始-1，确保首次切换必定执行

    private TextView tvCartBadge;

    private static final int TAB_HOME = 0;
    private static final int TAB_ORDERS = 1;
    private static final int TAB_PROFILE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化购物车角标视图（必须在 loadFromDb 之前，避免回调时 NPE）
        tvCartBadge = findViewById(R.id.tv_cart_badge);

        // 初始化数据库（首次运行自动建表+插入预置数据）
        DatabaseHelper.init(this);

        com.example.dingcan.manager.AddressManager.init(this);
        com.example.dingcan.manager.FavoriteManager.init(this);
        com.example.dingcan.manager.CouponManager.init(this);

        CartManager.getInstance().loadFromDb();

        initFragments();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnNavigationItemSelectedListener(this);

        switchFragment(TAB_HOME);

        View cartBadgeLayout = findViewById(R.id.layout_cart_badge);
        cartBadgeLayout.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(
                    MainActivity.this, com.example.dingcan.activity.CartActivity.class);
            startActivity(intent);
        });

        CartManager.getInstance().setOnCartChangeListener(new OnCartChangeListener() {
            @Override
            public void onCartChanged(int itemCount) {
                runOnUiThread(() -> updateCartBadge(itemCount));
            }
        });
    }

    private void initFragments() {
        fragments = new ArrayList<>();
        fragments.add(new HomeFragment());
        fragments.add(new OrderListFragment());
        fragments.add(new ProfileFragment());

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        for (Fragment f : fragments) {
            ft.add(R.id.fragment_container, f);
            ft.hide(f);
        }
        ft.commit();
    }

    /**
     * 切换Fragment（show/hide方式，避免重建）
     */
    private void switchFragment(int index) {
        if (index == currentTabIndex) return;

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        // 首次切换时不隐藏（currentTabIndex=-1）
        if (currentTabIndex >= 0) {
            ft.hide(fragments.get(currentTabIndex));
        }
        ft.show(fragments.get(index));
        ft.commit();

        currentTabIndex = index;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            switchFragment(TAB_HOME);
            return true;
        } else if (id == R.id.nav_orders) {
            switchFragment(TAB_ORDERS);
            return true;
        } else if (id == R.id.nav_profile) {
            switchFragment(TAB_PROFILE);
            return true;
        }
        return false;
    }

    private void updateCartBadge(int count) {
        if (count > 0) {
            tvCartBadge.setVisibility(View.VISIBLE);
            tvCartBadge.setText(String.valueOf(Math.min(count, 99)));
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge(CartManager.getInstance().getItemCount());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        CartManager.getInstance().setOnCartChangeListener(null);
    }
}
