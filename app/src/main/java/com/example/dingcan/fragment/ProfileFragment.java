package com.example.dingcan.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.dingcan.R;
import com.example.dingcan.activity.AddressActivity;
import com.example.dingcan.activity.DishDetailActivity;
import com.example.dingcan.db.DishDao;
import com.example.dingcan.manager.CouponManager;
import com.example.dingcan.manager.FavoriteManager;
import com.example.dingcan.manager.UserManager;
import com.example.dingcan.model.Dish;
import com.example.dingcan.model.UserProfile;
import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.PriceFormatter;

import java.util.List;

/**
 * 个人中心Fragment
 */
public class ProfileFragment extends Fragment {

    private TextView tvAvatar, tvNickname, tvPhone;

    // 可选头像 emoji（仅使用广泛兼容的表情）
    private static final String[] AVATARS = {
        "😊", "😎", "😋", "😄", "😍",
        "🐱", "🐶", "🐼", "🐰", "🐤",
        "🍕", "🍔", "🍜", "🍣", "🎂",
        "☕", "⭐", "🔥", "🌈", "🎵"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvAvatar = view.findViewById(R.id.tv_avatar);
        tvNickname = view.findViewById(R.id.tv_nickname);
        tvPhone = view.findViewById(R.id.tv_phone);

        tvAvatar.setOnClickListener(v -> showEditProfileDialog());
        tvNickname.setOnClickListener(v -> showEditProfileDialog());

        view.findViewById(R.id.menu_address).setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AddressActivity.class));
        });

        view.findViewById(R.id.menu_favorites).setOnClickListener(v -> showFavoritesDialog());

        view.findViewById(R.id.menu_coupons).setOnClickListener(v -> showCouponsDialog());

        view.findViewById(R.id.menu_service).setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("📞 客服热线")
                    .setMessage("客服电话：400-888-8888\n"
                            + "服务时间：09:00 - 21:00\n\n"
                            + "在线客服：叮餐App内消息\n"
                            + "邮箱：service@dingcan.com")
                    .setPositiveButton("知道了", null)
                    .show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshProfile();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refreshProfile();
        }
    }

    private void refreshProfile() {
        UserProfile user = UserManager.getInstance().getCurrentUser();
        if (user != null) {
            String emoji = user.getAvatarResId();
            tvAvatar.setText(emoji != null && !emoji.isEmpty() ? emoji : "😊");
            tvNickname.setText(user.getNickname());
            tvPhone.setText(user.getPhone());
        }
    }

    /** 编辑个人资料（含头像选择） */
    private void showEditProfileDialog() {
        UserProfile user = UserManager.getInstance().getCurrentUser();
        if (user == null) return;

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 0);

        TextView avatarLabel = new TextView(getContext());
        avatarLabel.setText("选择头像");
        avatarLabel.setTextSize(14);
        avatarLabel.setTextColor(0xFF757575);
        layout.addView(avatarLabel);

        final int[] selectedIdx = {0};
        String currentEmoji = user.getAvatarResId();
        if (currentEmoji != null) {
            for (int i = 0; i < AVATARS.length; i++) {
                if (AVATARS[i].equals(currentEmoji)) { selectedIdx[0] = i; break; }
            }
        }

        // emoji 网格（4列）
        LinearLayout grid = new LinearLayout(getContext());
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setPadding(0, 8, 0, 8);
        final TextView[] selectedView = {null};

        for (int row = 0; row < AVATARS.length / 4; row++) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 4; col++) {
                int idx = row * 4 + col;
                TextView tv = new TextView(getContext());
                tv.setText(AVATARS[idx]);
                tv.setTextSize(28);
                tv.setGravity(android.view.Gravity.CENTER);
                tv.setPadding(12, 8, 12, 8);
                if (idx == selectedIdx[0]) {
                    tv.setBackgroundColor(0x20FF5722);
                    selectedView[0] = tv;
                }
                tv.setOnClickListener(click -> {
                    if (selectedView[0] != null) {
                        selectedView[0].setBackgroundColor(0x00000000);
                    }
                    tv.setBackgroundColor(0x20FF5722);
                    selectedView[0] = tv;
                    selectedIdx[0] = idx;
                });
                rowLayout.addView(tv);
            }
            grid.addView(rowLayout);
        }
        layout.addView(grid);

        EditText etNick = new EditText(getContext());
        etNick.setHint("昵称");
        etNick.setText(user.getNickname());
        layout.addView(etNick);

        EditText etPhone = new EditText(getContext());
        etPhone.setHint("手机号");
        etPhone.setText(user.getPhone());
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 12;
        etPhone.setLayoutParams(lp);
        layout.addView(etPhone);

        new AlertDialog.Builder(getContext())
                .setTitle("编辑资料")
                .setView(layout)
                .setPositiveButton("保存", (d, w) -> {
                    user.setAvatarResId(AVATARS[selectedIdx[0]]);
                    user.setNickname(etNick.getText().toString().trim());
                    user.setPhone(etPhone.getText().toString().trim());
                    UserManager.getInstance().updateProfile(user);
                    refreshProfile();
                    Toast.makeText(getContext(), "已保存", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /** 收藏对话框 — 可点击跳转、长按取消 */
    private void showFavoritesDialog() {
        List<Long> favIds = FavoriteManager.getInstance().getFavoriteIds();
        if (favIds.isEmpty()) {
            new AlertDialog.Builder(getContext())
                    .setTitle("⭐ 我的收藏")
                    .setMessage("还没有收藏菜品\n\n在菜品详情页点击 ☆ 即可收藏")
                    .setPositiveButton("知道了", null)
                    .show();
            return;
        }

        DishDao dishDao = new DishDao();
        ScrollView sv = new ScrollView(getContext());
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        for (Long id : favIds) {
            Dish dish = dishDao.getById(id);
            if (dish == null) continue;

            TextView tv = new TextView(getContext());
            tv.setText("• " + dish.getName() + "  " + PriceFormatter.format(dish.getPrice()));
            tv.setTextSize(15);
            tv.setTextColor(0xFF212121);
            tv.setPadding(8, 14, 8, 14);
            tv.setBackgroundResource(android.R.drawable.list_selector_background);

            tv.setOnClickListener(click -> {
                Intent intent = new Intent(getActivity(), DishDetailActivity.class);
                intent.putExtra(Constants.EXTRA_DISH_ID, dish.getId());
                startActivity(intent);
            });

            tv.setOnLongClickListener(longClick -> {
                new AlertDialog.Builder(getContext())
                        .setTitle("取消收藏")
                        .setMessage("确定取消收藏「" + dish.getName() + "」吗？")
                        .setPositiveButton("确定", (d, w) -> {
                            FavoriteManager.getInstance().toggle(dish.getId());
                            Toast.makeText(getContext(), "已取消收藏", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("取消", null)
                        .show();
                return true;
            });

            layout.addView(tv);
            View div = new View(getContext());
            div.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            div.setBackgroundColor(0xFFE0E0E0);
            layout.addView(div);
        }
        sv.addView(layout);

        new AlertDialog.Builder(getContext())
                .setTitle("⭐ 我的收藏（" + favIds.size() + "个）")
                .setView(sv)
                .setPositiveButton("关闭", null)
                .show();
    }

    /** 优惠券对话框 — 可领取 */
    private void showCouponsDialog() {
        List<CouponManager.Coupon> owned = CouponManager.getInstance().getOwned();
        List<CouponManager.Coupon> claimable = CouponManager.getInstance().getClaimable();

        ScrollView sv = new ScrollView(getContext());
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        TextView ownedTitle = new TextView(getContext());
        ownedTitle.setText("📋 已领取（" + owned.size() + "张），结算时可使用");
        ownedTitle.setTextSize(13);
        ownedTitle.setTextColor(0xFF757575);
        ownedTitle.setPadding(0, 0, 0, 8);
        layout.addView(ownedTitle);

        if (owned.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("暂无可用优惠券");
            empty.setTextSize(14);
            empty.setTextColor(0xFFBDBDBD);
            empty.setPadding(0, 0, 0, 16);
            layout.addView(empty);
        } else {
            for (CouponManager.Coupon c : owned) {
                layout.addView(couponRow(c, false));
            }
        }

        View sep = new View(getContext());
        sep.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1));
        sep.setBackgroundColor(0xFFE0E0E0);
        sep.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 8));
        layout.addView(sep);

        TextView claimTitle = new TextView(getContext());
        claimTitle.setText("🎫 可领取（" + claimable.size() + "张）");
        claimTitle.setTextSize(13);
        claimTitle.setTextColor(0xFF757575);
        claimTitle.setPadding(0, 8, 0, 8);
        layout.addView(claimTitle);

        if (claimable.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("已全部领取");
            empty.setTextSize(14);
            empty.setTextColor(0xFFBDBDBD);
            layout.addView(empty);
        } else {
            for (CouponManager.Coupon c : claimable) {
                layout.addView(couponRow(c, true));
            }
        }

        sv.addView(layout);

        new AlertDialog.Builder(getContext())
                .setTitle("🎫 优惠券中心")
                .setView(sv)
                .setPositiveButton("关闭", null)
                .show();
    }

    private LinearLayout couponRow(CouponManager.Coupon c, boolean showClaim) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(12, 12, 12, 12);
        row.setBackgroundColor(0xFFFAFAFA);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) row.getLayoutParams()).bottomMargin = 6;

        LinearLayout left = new LinearLayout(getContext());
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tvTitle = new TextView(getContext());
        tvTitle.setText((showClaim ? "🎫 " : "✅ ") + c.title);
        tvTitle.setTextSize(15);
        tvTitle.setTextColor(showClaim ? 0xFF212121 : 0xFF4CAF50);
        left.addView(tvTitle);

        TextView tvDesc = new TextView(getContext());
        tvDesc.setText(c.desc);
        tvDesc.setTextSize(12);
        tvDesc.setTextColor(0xFF999999);
        left.addView(tvDesc);

        row.addView(left);

        if (showClaim) {
            TextView btn = new TextView(getContext());
            btn.setText("领取");
            btn.setTextSize(13);
            btn.setTextColor(0xFFFFFFFF);
            btn.setBackgroundColor(0xFFFF5722);
            btn.setPadding(16, 8, 16, 8);
            btn.setOnClickListener(click -> {
                CouponManager.getInstance().claim(c.id);
                Toast.makeText(getContext(), "已领取：" + c.title, Toast.LENGTH_SHORT).show();
                click.setEnabled(false);
                btn.setText("已领");
                btn.setBackgroundColor(0xFFBDBDBD);
            });
            row.addView(btn);
        }

        return row;
    }
}
