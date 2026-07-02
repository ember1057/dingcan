package com.example.dingcan.activity;

import androidx.appcompat.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dingcan.R;
import com.example.dingcan.manager.AddressManager;

import java.util.List;

/**
 * 收货地址管理 — 支持添加、编辑、删除、设默认
 */
public class AddressActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private AddressAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        layoutEmpty = findViewById(R.id.layout_empty);
        recyclerView = findViewById(R.id.recycler_address);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btn_add_address).setOnClickListener(v -> showEditDialog(null));

        loadAddresses();
    }

    private void loadAddresses() {
        List<AddressManager.Address> list = AddressManager.getInstance().getAddressList();

        if (list.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new AddressAdapter(list);
            recyclerView.setAdapter(adapter);
        }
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
        loadAddresses();
    }

    // ========== 编辑弹窗 ==========

    private void showEditDialog(AddressManager.Address existing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_address_edit, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.et_addr_title);
        EditText etDetail = dialogView.findViewById(R.id.et_addr_detail);
        EditText etContact = dialogView.findViewById(R.id.et_addr_contact);
        EditText etPhone = dialogView.findViewById(R.id.et_addr_phone);

        boolean isEdit = existing != null;
        if (isEdit) {
            etTitle.setText(existing.title);
            etDetail.setText(existing.detail);
            etContact.setText(existing.contact);
            etPhone.setText(existing.phone);
        }

        builder.setTitle(isEdit ? "编辑地址" : "添加新地址");
        builder.setPositiveButton("保存", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String detail = etDetail.getText().toString().trim();
            String contact = etContact.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (detail.isEmpty()) {
                Toast.makeText(this, "请输入详细地址", Toast.LENGTH_SHORT).show();
                return;
            }
            if (title.isEmpty()) title = "其他";
            if (contact.isEmpty()) contact = "收货人";

            if (isEdit) {
                AddressManager.getInstance().updateAddress(
                        existing.id, title, detail, contact, phone);
            } else {
                AddressManager.getInstance().addAddress(
                        title, detail, contact, phone);
            }
            loadAddresses();
        });
        builder.setNegativeButton("取消", null);

        if (isEdit) {
            builder.setNeutralButton("删除", (dialog, which) -> {
                new AlertDialog.Builder(this)
                        .setTitle("删除地址")
                        .setMessage("确定删除这个地址吗？")
                        .setPositiveButton("删除", (d, w) -> {
                            AddressManager.getInstance().deleteAddress(existing.id);
                            loadAddresses();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            });
        }

        builder.show();
    }

    // ========== RecyclerView Adapter ==========

    private class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.VH> {
        private final List<AddressManager.Address> list;
        private final int defaultIdx;

        AddressAdapter(List<AddressManager.Address> list) {
            this.list = list;
            this.defaultIdx = AddressManager.getInstance().getDefaultIndex();
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_address, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            AddressManager.Address addr = list.get(pos);
            h.tvTag.setText(addr.title);
            h.tvContact.setText(addr.contact);
            h.tvPhone.setText(addr.phone);
            h.tvDetail.setText(addr.detail);
            h.tvDefault.setVisibility(pos == defaultIdx ? View.VISIBLE : View.GONE);

            h.itemView.setOnClickListener(v -> {
                AddressManager.getInstance().setDefault(pos);
                Toast.makeText(AddressActivity.this,
                        "已选择地址", Toast.LENGTH_SHORT).show();
                finish();
            });

            h.tvEdit.setOnClickListener(v -> showEditDialog(addr));

            h.itemView.setOnLongClickListener(v -> {
                AddressManager.getInstance().setDefault(pos);
                loadAddresses();
                Toast.makeText(AddressActivity.this,
                        "已设为默认地址", Toast.LENGTH_SHORT).show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTag, tvDefault, tvContact, tvPhone, tvDetail, tvEdit;
            VH(View v) {
                super(v);
                tvTag = v.findViewById(R.id.tv_addr_tag);
                tvDefault = v.findViewById(R.id.tv_addr_default);
                tvContact = v.findViewById(R.id.tv_contact);
                tvPhone = v.findViewById(R.id.tv_phone);
                tvDetail = v.findViewById(R.id.tv_detail);
                tvEdit = v.findViewById(R.id.tv_edit);
            }
        }
    }
}
