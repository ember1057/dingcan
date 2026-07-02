package com.example.dingcan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.dingcan.R;
import com.example.dingcan.db.DishDao;
import com.example.dingcan.db.MerchantDao;
import com.example.dingcan.manager.CartManager;
import com.example.dingcan.manager.FavoriteManager;
import com.example.dingcan.model.CartItem;
import com.example.dingcan.utils.ImageUtils;
import com.example.dingcan.model.Dish;
import com.example.dingcan.model.Merchant;
import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.PriceFormatter;

/**
 * 菜品详情Activity：展示菜品完整信息 + 加入购物车
 */
public class DishDetailActivity extends AppCompatActivity {

    private TextView tvEmoji, tvName, tvPrice, tvOriginalPrice, tvSales, tvRating, tvDesc;
    private TextView tvCalories, tvProtein, tvFat, tvCarbs;
    private TextView tvNutritionDetail, tvFavorite;

    private DishDao dishDao;
    private MerchantDao merchantDao;
    private Dish dish;
    private Merchant merchant;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dish_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        long dishId = getIntent().getLongExtra(Constants.EXTRA_DISH_ID, -1);
        if (dishId == -1) {
            finish();
            return;
        }

        dishDao = new DishDao();
        merchantDao = new MerchantDao();

        initViews();
        loadDish(dishId);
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
        tvEmoji = findViewById(R.id.tv_detail_emoji);
        tvName = findViewById(R.id.tv_detail_name);
        tvPrice = findViewById(R.id.tv_detail_price);
        tvOriginalPrice = findViewById(R.id.tv_detail_original_price);
        tvSales = findViewById(R.id.tv_detail_sales);
        tvRating = findViewById(R.id.tv_detail_rating);
        tvDesc = findViewById(R.id.tv_detail_desc);
        tvCalories = findViewById(R.id.tv_nut_calories);
        tvProtein = findViewById(R.id.tv_nut_protein);
        tvFat = findViewById(R.id.tv_nut_fat);
        tvCarbs = findViewById(R.id.tv_nut_carbs);
        tvNutritionDetail = findViewById(R.id.tv_nutrition_detail);
        tvFavorite = findViewById(R.id.tv_favorite);

        tvFavorite.setOnClickListener(v -> {
            if (dish != null) {
                FavoriteManager.getInstance().toggle(dish.getId());
                updateFavoriteIcon();
            }
        });

        tvNutritionDetail.setOnClickListener(v -> showNutritionDialog());

        Button btnAddToCart = findViewById(R.id.btn_add_to_cart);
        btnAddToCart.setOnClickListener(v -> showQuantityDialog());
    }

    private void loadDish(long dishId) {
        dish = dishDao.getById(dishId);
        if (dish == null) {
            finish();
            return;
        }
        merchant = merchantDao.getById(dish.getMerchantId());

        tvName.setText(dish.getName());
        tvPrice.setText(PriceFormatter.format(dish.getPrice()));
        tvSales.setText(String.valueOf(dish.getMonthlySales()));
        tvRating.setText(String.valueOf(dish.getRating()));
        tvDesc.setText(dish.getDescription());

        if (dish.getOriginalPrice() > 0 && dish.getOriginalPrice() > dish.getPrice()) {
            tvOriginalPrice.setVisibility(View.VISIBLE);
            tvOriginalPrice.setText(PriceFormatter.format(dish.getOriginalPrice()));
            tvOriginalPrice.getPaint().setStrikeThruText(true);
        }

        tvCalories.setText(String.valueOf(dish.getCalories()));
        tvProtein.setText(String.valueOf(dish.getProtein()));
        tvFat.setText(String.valueOf(dish.getFat()));
        tvCarbs.setText(String.valueOf(dish.getCarbs()));

        setEmoji(dish.getName());
        updateFavoriteIcon();
    }

    private void updateFavoriteIcon() {
        if (dish != null && FavoriteManager.getInstance().isFavorite(dish.getId())) {
            tvFavorite.setText("★");
            tvFavorite.setTextColor(0xFFFF9800);
        } else {
            tvFavorite.setText("☆");
            tvFavorite.setTextColor(0xFFBDBDBD);
        }
    }

    private void setEmoji(String name) {
        tvEmoji.setText(ImageUtils.guessFoodEmoji(name));
    }

    private void showQuantityDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_quantity, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.show();

        TextView tvQty = dialogView.findViewById(R.id.tv_qty);
        Button btnMinus = dialogView.findViewById(R.id.btn_qty_minus);
        Button btnPlus = dialogView.findViewById(R.id.btn_qty_plus);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm);

        quantity = 1;
        tvQty.setText(String.valueOf(quantity));

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQty.setText(String.valueOf(quantity));
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (quantity < 99) {
                quantity++;
                tvQty.setText(String.valueOf(quantity));
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            addToCart();
            dialog.dismiss();
        });
    }

    private void addToCart() {
        if (merchant == null) return;

        CartItem item = new CartItem();
        item.setDishId(dish.getId());
        item.setDishName(dish.getName());
        item.setPrice(dish.getPrice());
        item.setQuantity(quantity);
        item.setMerchantId(merchant.getId());
        item.setMerchantName(merchant.getName());
        item.setImageResId(dish.getImageResId());

        CartManager.getInstance().addItem(item);
        Toast.makeText(this,
                "已加入购物车 x" + quantity + "：" + dish.getName(),
                Toast.LENGTH_SHORT).show();
    }

    private void showNutritionDialog() {
        if (dish == null) return;
        String msg = "🔥 热量: " + dish.getCalories() + " kcal\n"
                + "💪 蛋白质: " + dish.getProtein() + " g\n"
                + "🧈 脂肪: " + dish.getFat() + " g\n"
                + "🍚 碳水: " + dish.getCarbs() + " g";
        new AlertDialog.Builder(this)
                .setTitle(dish.getName() + " - 营养信息")
                .setMessage(msg)
                .setPositiveButton("知道了", null)
                .show();
    }
}
