package com.example.dingcan.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.dingcan.R;
import com.example.dingcan.activity.MerchantActivity;
import com.example.dingcan.adapter.MerchantAdapter;
import com.example.dingcan.callback.OnMerchantClickListener;
import com.example.dingcan.db.DishDao;
import com.example.dingcan.db.MerchantDao;
import com.example.dingcan.model.Dish;
import com.example.dingcan.model.Merchant;
import com.example.dingcan.utils.Constants;

import java.util.List;

/**
 * 首页Fragment：展示商家列表 + 搜索功能
 */
public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private SearchView searchView;
    private MerchantAdapter adapter;
    private MerchantDao merchantDao;
    private List<Merchant> allMerchants;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        merchantDao = new MerchantDao();

        recyclerView = view.findViewById(R.id.recycler_merchants);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new MerchantAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnMerchantClickListener(new OnMerchantClickListener() {
            @Override
            public void onMerchantClick(Merchant merchant) {
                Intent intent = new Intent(getActivity(), MerchantActivity.class);
                intent.putExtra(Constants.EXTRA_MERCHANT_ID, merchant.getId());
                startActivity(intent);
            }
        });

        SwipeRefreshLayout swipeRefresh = view.findViewById(R.id.swipe_refresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(() -> {
            loadMerchants();
            swipeRefresh.setRefreshing(false);
        });

        searchView = view.findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });

        loadMerchants();
    }

    private void loadMerchants() {
        allMerchants = merchantDao.getAllOpen();
        adapter.setMerchants(allMerchants);
    }

    private void performSearch(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            adapter.setMerchants(allMerchants);
        } else {
            String kw = keyword.trim();
            List<Merchant> results = merchantDao.search(kw);
            // 同时搜索菜品名，匹配菜品的商家也加入结果（去重）
            DishDao dishDao = new DishDao();
            List<Dish> matchedDishes = dishDao.search(kw);
            for (Dish d : matchedDishes) {
                boolean found = false;
                for (Merchant m : results) {
                    if (m.getId() == d.getMerchantId()) { found = true; break; }
                }
                if (!found) {
                    Merchant m = merchantDao.getById(d.getMerchantId());
                    if (m != null) results.add(m);
                }
            }
            adapter.setMerchants(results);
        }
    }
}
