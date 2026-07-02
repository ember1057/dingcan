package com.example.dingcan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.adapter.CategoryAdapter;
import com.example.dingcan.adapter.DishAdapter;
import com.example.dingcan.callback.OnDishClickListener;
import com.example.dingcan.db.CategoryDao;
import com.example.dingcan.db.DishDao;
import com.example.dingcan.db.MerchantDao;
import com.example.dingcan.manager.CartManager;
import com.example.dingcan.model.CartItem;
import com.example.dingcan.model.Category;
import com.example.dingcan.model.Dish;
import com.example.dingcan.model.Merchant;
import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.PriceFormatter;

import java.util.List;

/**
 * 商家详情Activity：展示商家信息 + 分类 + 菜品列表
 */
public class MerchantActivity extends AppCompatActivity {

    private TextView tvLogo, tvName, tvRating, tvSales, tvInfo, tvAnnouncement;
    private RecyclerView recyclerCategories, recyclerDishes;
    private CategoryAdapter categoryAdapter;
    private DishAdapter dishAdapter;

    private MerchantDao merchantDao;
    private CategoryDao categoryDao;
    private DishDao dishDao;

    private long merchantId;
    private List<Category> categories;
    private List<Dish> allDishes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merchant);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        merchantId = getIntent().getLongExtra(Constants.EXTRA_MERCHANT_ID, -1);
        if (merchantId == -1) {
            finish();
            return;
        }

        merchantDao = new MerchantDao();
        categoryDao = new CategoryDao();
        dishDao = new DishDao();

        initViews();
        loadMerchantInfo();
        loadCategoriesAndDishes();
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
        tvLogo = findViewById(R.id.tv_merchant_logo);
        tvName = findViewById(R.id.tv_merchant_name);
        tvRating = findViewById(R.id.tv_merchant_rating);
        tvSales = findViewById(R.id.tv_merchant_sales);
        tvInfo = findViewById(R.id.tv_merchant_info);
        tvAnnouncement = findViewById(R.id.tv_merchant_announcement);

        // 横向分类RecyclerView
        recyclerCategories = findViewById(R.id.recycler_categories);
        recyclerCategories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter();
        recyclerCategories.setAdapter(categoryAdapter);

        recyclerDishes = findViewById(R.id.recycler_dishes);
        recyclerDishes.setLayoutManager(new LinearLayoutManager(this));
        dishAdapter = new DishAdapter();
        recyclerDishes.setAdapter(dishAdapter);

        categoryAdapter.setOnCategoryClickListener((category, position) -> {
            filterDishesByCategory(category.getId());
        });

        dishAdapter.setOnDishClickListener(new OnDishClickListener() {
            @Override
            public void onDishClick(Dish dish) {
                Intent intent = new Intent(MerchantActivity.this,
                        DishDetailActivity.class);
                intent.putExtra(Constants.EXTRA_DISH_ID, dish.getId());
                startActivity(intent);
            }

            @Override
            public void onAddToCart(Dish dish) {
                Merchant merchant = merchantDao.getById(merchantId);
                addToCart(dish, merchant);
            }
        });
    }

    private void loadMerchantInfo() {
        Merchant merchant = merchantDao.getById(merchantId);
        if (merchant == null) return;

        String name = merchant.getName();
        tvLogo.setText(name != null && !name.isEmpty() ? name.substring(0, 1) : "店");
        tvName.setText(merchant.getName());
        tvRating.setText(String.valueOf(merchant.getRating()));
        tvSales.setText(String.valueOf(merchant.getMonthlySales()));
        tvAnnouncement.setText(merchant.getAnnouncement());

        String info = "起送" + PriceFormatter.format(merchant.getMinPrice()) +
                " | 配送" + PriceFormatter.format(merchant.getDeliveryFee()) +
                " | " + merchant.getDeliveryTime() +
                " | " + merchant.getDistance();
        tvInfo.setText(info);
    }

    private void loadCategoriesAndDishes() {
        categories = categoryDao.getByMerchantId(merchantId);
        allDishes = dishDao.getByMerchantId(merchantId);

        categoryAdapter.setCategories(categories);

        // 默认显示第一个分类的菜品
        if (!categories.isEmpty()) {
            filterDishesByCategory(categories.get(0).getId());
        } else {
            dishAdapter.setDishes(allDishes);
        }
    }

    private void filterDishesByCategory(long categoryId) {
        List<Dish> filtered = dishDao.getByCategoryId(categoryId);
        if (filtered == null || filtered.isEmpty()) {
            // 如果没有菜品属于该分类，显示所有
            dishAdapter.setDishes(allDishes);
        } else {
            dishAdapter.setDishes(filtered);
        }
    }

    private void addToCart(Dish dish, Merchant merchant) {
        CartItem item = new CartItem();
        item.setDishId(dish.getId());
        item.setDishName(dish.getName());
        item.setPrice(dish.getPrice());
        item.setQuantity(1);
        item.setMerchantId(merchant.getId());
        item.setMerchantName(merchant.getName());
        item.setImageResId(dish.getImageResId());

        CartManager.getInstance().addItem(item);
        Toast.makeText(this,
                "已加入购物车：" + dish.getName(), Toast.LENGTH_SHORT).show();
    }
}
