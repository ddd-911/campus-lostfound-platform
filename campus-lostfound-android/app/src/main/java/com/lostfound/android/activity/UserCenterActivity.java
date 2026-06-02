package com.lostfound.android.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lostfound.android.R;
import com.lostfound.android.adapter.ClaimAdapter;
import com.lostfound.android.adapter.GoodsAdapter;
import com.lostfound.android.bean.ClaimBean;
import com.lostfound.android.bean.FindGoodsBean;
import com.lostfound.android.bean.LostGoodsBean;
import com.lostfound.android.network.ApiService;
import com.lostfound.android.network.HttpUtil;
import com.lostfound.android.network.Result;
import com.lostfound.android.util.SpUtil;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserCenterActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private RecyclerView rvList;
    private View headerInfo, statsSection;

    // 统计
    private TextView tvLostCount, tvFindCount;
    private TextView tvUserName, tvUserId;

    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_center);

        initViews();
        loadUserStats();

        int defaultTab = getIntent().getIntExtra("tab", 0);
        loadTabData(defaultTab);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                loadTabData(tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // 默认选中 tab
        TabLayout.Tab tab = tabLayout.getTabAt(defaultTab);
        if (tab != null) tab.select();
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tabLayout);
        rvList = findViewById(R.id.rvList);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserId = findViewById(R.id.tvUserId);
        tvLostCount = findViewById(R.id.tvLostCount);
        tvFindCount = findViewById(R.id.tvFindCount);

        // 动态设置 3 个标签
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("我的发布"));
        tabLayout.addTab(tabLayout.newTab().setText("我的认领"));
        tabLayout.addTab(tabLayout.newTab().setText("收到的申请"));

        // 显示用户信息
        String realName = SpUtil.getString("realName", "用户");
        String username = SpUtil.getString("username", "");
        tvUserName.setText(realName);
        tvUserId.setText("学号：" + username);
    }

    // ===================== 加载统计数据 =====================
    private void loadUserStats() {
        long userId = SpUtil.getLong("userId", 0);
        if (userId == 0) return;

        // 我的失物数
        HttpUtil.get(ApiService.LOST_MY + userId, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<LostGoodsBean>>(){}.getType();
                        List<LostGoodsBean> list = gson.fromJson(gson.toJson(result.getData()), listType);
                        if (list != null) {
                            tvLostCount.setText(String.valueOf(list.size()));
                        }
                    }
                } catch (Exception ignored) {}
            }
            @Override public void onFailure(String error) {}
        });

        // 我的拾物数
        HttpUtil.get(ApiService.FIND_MY + userId, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<FindGoodsBean>>(){}.getType();
                        List<FindGoodsBean> list = gson.fromJson(gson.toJson(result.getData()), listType);
                        if (list != null) {
                            tvFindCount.setText(String.valueOf(list.size()));
                        }
                    }
                } catch (Exception ignored) {}
            }
            @Override public void onFailure(String error) {}
        });
    }

    // ===================== 加载 Tab 数据 =====================
    private void loadTabData(int position) {
        long userId = SpUtil.getLong("userId", 0);
        if (userId == 0) return;

        switch (position) {
            case 0: loadMyPublished(userId); break;
            case 1: loadMyClaims(userId); break;
            case 2: loadReceivedClaims(userId); break;
        }
    }

    // ===================== 我的发布（失物 + 拾物混合） =====================
    private void loadMyPublished(long userId) {
        // 加载失物
        HttpUtil.get(ApiService.LOST_MY + userId, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String lostResponse) {
                try {
                    Result lostResult = gson.fromJson(lostResponse, Result.class);
                    if (lostResult != null && lostResult.isSuccess()) {
                        Type lostType = new TypeToken<List<LostGoodsBean>>(){}.getType();
                        List<LostGoodsBean> lostList = gson.fromJson(gson.toJson(lostResult.getData()), lostType);

                        // 加载拾物
                        HttpUtil.get(ApiService.FIND_MY + userId, new HttpUtil.HttpCallback() {
                            @Override
                            public void onSuccess(String findResponse) {
                                try {
                                    Result findResult = gson.fromJson(findResponse, Result.class);
                                    List<Object> combined = new ArrayList<>();
                                    if (lostList != null) combined.addAll(lostList);
                                    if (findResult != null && findResult.isSuccess()) {
                                        Type findType = new TypeToken<List<FindGoodsBean>>(){}.getType();
                                        List<FindGoodsBean> findList = gson.fromJson(gson.toJson(findResult.getData()), findType);
                                        if (findList != null) combined.addAll(findList);
                                    }
                                    displayMixedList(combined);
                                } catch (Exception ignored) {}
                            }
                            @Override public void onFailure(String error) {}
                        });
                    }
                } catch (Exception ignored) {}
            }
            @Override public void onFailure(String error) {}
        });
    }

    private void displayMixedList(List<Object> items) {
        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "暂无发布记录", Toast.LENGTH_SHORT).show();
            return;
        }

        // 简单处理：先显示失物再显示拾物，各自用对应 adapter
        List<LostGoodsBean> lostItems = new ArrayList<>();
        List<FindGoodsBean> findItems = new ArrayList<>();

        for (Object item : items) {
            if (item instanceof LostGoodsBean) {
                lostItems.add((LostGoodsBean) item);
            } else if (item instanceof FindGoodsBean) {
                findItems.add((FindGoodsBean) item);
            }
        }

        if (!lostItems.isEmpty() && findItems.isEmpty()) {
            GoodsAdapter adapter = new GoodsAdapter(this, lostItems, "lost");
            rvList.setLayoutManager(new LinearLayoutManager(this));
            rvList.setAdapter(adapter);
            adapter.setOnItemClickListener((pos, id, type) -> {
                startActivity(new android.content.Intent(this, GoodsDetailActivity.class)
                        .putExtra("type", type).putExtra("id", id));
            });
        } else if (!findItems.isEmpty() && lostItems.isEmpty()) {
            GoodsAdapter adapter = new GoodsAdapter(this, findItems, "find");
            rvList.setLayoutManager(new LinearLayoutManager(this));
            rvList.setAdapter(adapter);
            adapter.setOnItemClickListener((pos, id, type) -> {
                startActivity(new android.content.Intent(this, GoodsDetailActivity.class)
                        .putExtra("type", type).putExtra("id", id));
            });
        } else {
            // 混合显示：全部用 "lost" 类型显示，只显示名称和状态
            List<LostGoodsBean> mixed = new ArrayList<>();
            mixed.addAll(lostItems);
            for (FindGoodsBean f : findItems) {
                LostGoodsBean l = new LostGoodsBean();
                l.setId(f.getId());
                l.setGoodsName(f.getGoodsName());
                l.setLostAddress(f.getFindAddress());
                l.setLostTime(f.getFindTime());
                l.setTypeName(f.getTypeName());
                l.setStatus(f.getStatus());
                l.setUserName(f.getUserName());
                mixed.add(l);
            }
            GoodsAdapter adapter = new GoodsAdapter(this, mixed, "lost");
            rvList.setLayoutManager(new LinearLayoutManager(this));
            rvList.setAdapter(adapter);
            adapter.setOnItemClickListener((pos, id, type) -> {
                // 需要判断是失物还是拾物
                startActivity(new android.content.Intent(this, GoodsDetailActivity.class)
                        .putExtra("type", type).putExtra("id", id));
            });
        }
    }

    // ===================== 我的认领 =====================
    private void loadMyClaims(long userId) {
        HttpUtil.get(ApiService.CLAIM_MY + userId, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<ClaimBean>>(){}.getType();
                        List<ClaimBean> list = gson.fromJson(gson.toJson(result.getData()), listType);
                        displayClaims(list);
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(UserCenterActivity.this, "加载认领记录失败", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===================== 收到的申请 =====================
    private void loadReceivedClaims(long userId) {
        HttpUtil.get(ApiService.CLAIM_RECEIVED + userId, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<ClaimBean>>(){}.getType();
                        List<ClaimBean> list = gson.fromJson(gson.toJson(result.getData()), listType);
                        displayReceivedClaims(list);
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(UserCenterActivity.this, "加载收到的申请失败", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===================== 显示我的认领（仅查看） =====================
    private void displayClaims(List<ClaimBean> claims) {
        if (claims == null || claims.isEmpty()) {
            Toast.makeText(this, "暂无认领记录", Toast.LENGTH_SHORT).show();
            rvList.setAdapter(null);
            return;
        }

        rvList.setLayoutManager(new LinearLayoutManager(this));
        ClaimAdapter adapter = new ClaimAdapter(this, claims, false);
        rvList.setAdapter(adapter);
    }

    // ===================== 显示收到的申请（可审核） =====================
    private void displayReceivedClaims(List<ClaimBean> claims) {
        if (claims == null || claims.isEmpty()) {
            Toast.makeText(this, "暂未收到认领申请", Toast.LENGTH_SHORT).show();
            rvList.setAdapter(null);
            return;
        }

        rvList.setLayoutManager(new LinearLayoutManager(this));
        ClaimAdapter adapter = new ClaimAdapter(this, claims, true);
        adapter.setOnAuditListener(new ClaimAdapter.OnAuditListener() {
            @Override
            public void onApprove(long claimId) {
                auditClaim(claimId, 1);
            }

            @Override
            public void onReject(long claimId) {
                auditClaim(claimId, 2);
            }
        });
        rvList.setAdapter(adapter);
    }

    // ===================== 审核认领 =====================
    private void auditClaim(long claimId, int status) {
        String query = "id=" + claimId + "&status=" + status;

        new AlertDialog.Builder(this)
                .setTitle(status == 1 ? "确认通过？" : "确认驳回？")
                .setMessage(status == 1 ? "通过后，该物品将被标记为已认领完成" : "驳回后，申请人将收到通知")
                .setPositiveButton("确定", (d, which) -> {
                    HttpUtil.put(ApiService.CLAIM_AUDIT, query, new HttpUtil.HttpCallback() {
                        @Override
                        public void onSuccess(String response) {
                            try {
                                Result result = gson.fromJson(response, Result.class);
                                if (result != null && result.isSuccess()) {
                                    Toast.makeText(UserCenterActivity.this, result.getMsg(), Toast.LENGTH_SHORT).show();
                                    loadReceivedClaims(SpUtil.getLong("userId", 0));
                                }
                            } catch (Exception ignored) {}
                        }

                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(UserCenterActivity.this, "操作失败: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
