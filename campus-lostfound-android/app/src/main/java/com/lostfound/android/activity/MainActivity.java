package com.lostfound.android.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lostfound.android.R;
import com.lostfound.android.adapter.GoodsAdapter;
import com.lostfound.android.bean.FindGoodsBean;
import com.lostfound.android.bean.LostGoodsBean;
import com.lostfound.android.network.ApiService;
import com.lostfound.android.network.HttpUtil;
import com.lostfound.android.network.PageResult;
import com.lostfound.android.util.SpUtil;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;

    // 首页
    private RecyclerView rvGoods, rvMatch;
    private GoodsAdapter adapter, matchAdapter;
    private TabLayout tabLayout;
    private EditText etSearch;
    private Button btnSearch;

    // 我的页面
    private TextView tvMineName, tvMineId;

    private boolean showingLost = true;
    private int currentPage = 1;
    private boolean loadingMore = false;

    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SpUtil.init(this);

        // 检查登录
        if (SpUtil.getLong("userId", 0) == 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        initViews();
        setupBottomNav();
        showHomeTab();
    }

    private void initViews() {
        bottomNav = findViewById(R.id.bottomNav);
        swipeRefresh = findViewById(R.id.swipeRefresh);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showHomeTab();
                return true;
            } else if (id == R.id.nav_publish) {
                showPublishTab();
                return true;
            } else if (id == R.id.nav_mine) {
                showMineTab();
                return true;
            }
            return false;
        });
    }

    // ===================== 首页 =====================
    private void showHomeTab() {
        setContentView(R.layout.activity_main);
        bindHomeViews();
        loadSmartMatch();
        loadGoodsList(true, true);
        setupHomeListeners();
        // 恢复底部导航
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            else if (id == R.id.nav_publish) { showPublishTab(); return true; }
            else if (id == R.id.nav_mine) { showMineTab(); return true; }
            return false;
        });
    }

    private void bindHomeViews() {
        rvGoods = findViewById(R.id.rvGoods);
        rvMatch = findViewById(R.id.rvMatch);
        tabLayout = findViewById(R.id.tabLayout);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        bottomNav = findViewById(R.id.bottomNav);

        findViewById(R.id.publishContent).setVisibility(View.GONE);
        findViewById(R.id.mineContent).setVisibility(View.GONE);
        findViewById(R.id.homeContent).setVisibility(View.VISIBLE);
    }

    private void setupHomeListeners() {
        // 搜索
        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            currentPage = 1;
            loadGoodsList(showingLost, false);
        });

        // 下拉刷新
        swipeRefresh.setOnRefreshListener(() -> {
            currentPage = 1;
            loadGoodsList(showingLost, false);
            loadSmartMatch();
        });

        // Tab 切换
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                showingLost = tab.getPosition() == 0;
                currentPage = 1;
                loadGoodsList(showingLost, true);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // ===================== 智能匹配推荐 =====================
    private void loadSmartMatch() {
        HttpUtil.get(ApiService.MATCH_RECOMMEND, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    com.lostfound.android.network.Result result = gson.fromJson(response, com.lostfound.android.network.Result.class);
                    if (result != null && result.isSuccess()) {
                        // 解析匹配数据
                        String dataJson = gson.toJson(result.getData());
                        // 用 List<Map> 方式解析
                        java.util.List<java.util.Map<String, Object>> matches =
                                gson.fromJson(dataJson, new TypeToken<java.util.List<java.util.Map<String, Object>>>(){}.getType());
                        // 转为 LostGoodsBean 列表显示
                        List<LostGoodsBean> list = new ArrayList<>();
                        for (java.util.Map<String, Object> m : matches) {
                            LostGoodsBean bean = new LostGoodsBean();
                            bean.setId(m.get("lostId") != null ? ((Number)m.get("lostId")).longValue() : 0);
                            bean.setGoodsName(m.get("lostName") != null ? m.get("lostName").toString() : "");
                            bean.setLostAddress(m.get("lostAddress") != null ? m.get("lostAddress").toString() : "");
                            bean.setTypeName("推荐");
                            bean.setStatus(1);
                            bean.setUserName("智能匹配");
                            list.add(bean);
                        }
                        runOnUiThread(() -> {
                            matchAdapter = new GoodsAdapter(MainActivity.this, list, "lost");
                            rvMatch.setLayoutManager(new LinearLayoutManager(MainActivity.this,
                                    LinearLayoutManager.HORIZONTAL, false));
                            rvMatch.setAdapter(matchAdapter);
                            matchAdapter.setOnItemClickListener((pos, id, type) -> {
                                Intent intent = new Intent(MainActivity.this, GoodsDetailActivity.class);
                                intent.putExtra("type", "lost");
                                intent.putExtra("id", id);
                                startActivity(intent);
                            });
                        });
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(String error) {
                // 静默处理
            }
        });
    }

    // ===================== 加载物品列表 =====================
    private void loadGoodsList(boolean isLost, boolean showLoading) {
        showingLost = isLost;

        String keyword = etSearch != null ? etSearch.getText().toString().trim() : "";

        StringBuilder query = new StringBuilder();
        query.append("page=").append(currentPage).append("&size=10");
        if (!keyword.isEmpty()) {
            query.append("&keyword=").append(keyword);
        }

        String url = isLost ? ApiService.LOST_LIST : ApiService.FIND_LIST;

        Type pageType = TypeToken.getParameterized(PageResult.class,
                isLost ? LostGoodsBean.class : FindGoodsBean.class).getType();

        HttpUtil.get(url, query.toString(), pageType, new HttpUtil.Callback<PageResult>() {
            @Override
            public void onSuccess(PageResult pageData) {
                swipeRefresh.setRefreshing(false);

                if (pageData.getRecords() != null && !pageData.getRecords().isEmpty()) {
                    if (isLost) {
                        List<LostGoodsBean> list = pageData.getRecords();
                        adapter = new GoodsAdapter(MainActivity.this, list, "lost");
                    } else {
                        List<FindGoodsBean> list = pageData.getRecords();
                        adapter = new GoodsAdapter(MainActivity.this, list, "find");
                    }
                    rvGoods.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                    rvGoods.setAdapter(adapter);
                    adapter.setOnItemClickListener((position, id, type) -> {
                        Intent intent = new Intent(MainActivity.this, GoodsDetailActivity.class);
                        intent.putExtra("type", type);
                        intent.putExtra("id", id);
                        startActivity(intent);
                    });
                } else {
                    Toast.makeText(MainActivity.this, "暂无数据", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String error) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(MainActivity.this, "加载失败: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===================== 发布 Tab =====================
    private void showPublishTab() {
        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_publish);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { showHomeTab(); return true; }
            else if (id == R.id.nav_publish) return true;
            else if (id == R.id.nav_mine) { showMineTab(); return true; }
            return false;
        });

        findViewById(R.id.homeContent).setVisibility(View.GONE);
        findViewById(R.id.publishContent).setVisibility(View.VISIBLE);
        findViewById(R.id.mineContent).setVisibility(View.GONE);

        Button btnLost = findViewById(R.id.btnPublishLost);
        Button btnFind = findViewById(R.id.btnPublishFind);

        btnLost.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PublishLostActivity.class)));
        btnFind.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PublishFindActivity.class)));
    }

    // ===================== 我的 Tab =====================
    private void showMineTab() {
        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_mine);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { showHomeTab(); return true; }
            else if (id == R.id.nav_publish) { showPublishTab(); return true; }
            else if (id == R.id.nav_mine) return true;
            return false;
        });

        findViewById(R.id.homeContent).setVisibility(View.GONE);
        findViewById(R.id.publishContent).setVisibility(View.GONE);
        findViewById(R.id.mineContent).setVisibility(View.VISIBLE);

        tvMineName = findViewById(R.id.tvMineName);
        tvMineId = findViewById(R.id.tvMineId);

        // 显示用户信息
        String realName = SpUtil.getString("realName", "用户");
        String username = SpUtil.getString("username", "");
        tvMineName.setText(realName);
        tvMineId.setText("学号：" + username);

        findViewById(R.id.btnMyPublish).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, UserCenterActivity.class)
                        .putExtra("tab", 0))); // 我的发布 tab

        findViewById(R.id.btnMyClaims).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, UserCenterActivity.class)
                        .putExtra("tab", 1))); // 我的认领 tab

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            SpUtil.clear();
            Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
