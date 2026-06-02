package com.lostfound.android.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lostfound.android.R;
import com.lostfound.android.adapter.MessageAdapter;
import com.lostfound.android.bean.FindGoodsBean;
import com.lostfound.android.bean.LostGoodsBean;
import com.lostfound.android.bean.MessageBean;
import com.lostfound.android.network.ApiService;
import com.lostfound.android.network.HttpUtil;
import com.lostfound.android.network.Result;
import com.lostfound.android.util.SpUtil;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GoodsDetailActivity extends AppCompatActivity {

    private String type; // "lost" or "find"
    private long id;

    private TextView tvName, tvType, tvAddress, tvTime, tvDesc, tvStatus, tvPublisher, tvContact;
    private View colorBlock;
    private RecyclerView rvMessages;
    private Button btnClaim;
    private EditText etMessage;
    private Button btnSend;

    private List<MessageBean> messageList = new ArrayList<>();
    private MessageAdapter messageAdapter;
    private LostGoodsBean lostBean;
    private FindGoodsBean findBean;
    private Gson gson = new Gson();

    private int[] colors = {0xFF409EFF, 0xFF67C23A, 0xFFE6A23C, 0xFFF56C6C, 0xFF909399, 0xFFB37FEB};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goods_detail);

        type = getIntent().getStringExtra("type");
        id = getIntent().getLongExtra("id", 0);

        initViews();
        loadDetail();
        loadMessages();
    }

    private void initViews() {
        tvName = findViewById(R.id.tvGoodsName);
        tvType = findViewById(R.id.tvType);
        tvAddress = findViewById(R.id.tvAddress);
        tvTime = findViewById(R.id.tvTime);
        tvDesc = findViewById(R.id.tvDesc);
        tvStatus = findViewById(R.id.tvStatus);
        tvPublisher = findViewById(R.id.tvPublisher);
        tvContact = findViewById(R.id.tvContact);
        colorBlock = findViewById(R.id.colorBlock);
        btnClaim = findViewById(R.id.btnClaim);
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        btnClaim.setOnClickListener(v -> showClaimDialog());

        btnSend.setOnClickListener(v -> {
            String content = etMessage.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "请输入留言内容", Toast.LENGTH_SHORT).show();
                return;
            }
            sendMessage(content);
        });
    }

    // ===================== 加载物品详情 =====================
    private void loadDetail() {
        String url = ("lost".equals(type) ? ApiService.LOST_DETAIL : ApiService.FIND_DETAIL) + id;

        Type beanType = "lost".equals(type) ? LostGoodsBean.class : FindGoodsBean.class;

        HttpUtil.get(url, beanType, new HttpUtil.Callback<Object>() {
            @Override
            public void onSuccess(Object data) {
                if ("lost".equals(type) && data instanceof LostGoodsBean) {
                    lostBean = (LostGoodsBean) data;
                    displayLostDetail();
                } else if ("find".equals(type) && data instanceof FindGoodsBean) {
                    findBean = (FindGoodsBean) data;
                    displayFindDetail();
                }
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(GoodsDetailActivity.this, "加载详情失败: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayLostDetail() {
        if (lostBean == null) return;
        tvName.setText(lostBean.getGoodsName());
        tvType.setText(lostBean.getTypeName());
        tvAddress.setText("丢失地点：" + (lostBean.getLostAddress() != null ? lostBean.getLostAddress() : ""));
        tvTime.setText("丢失时间：" + (lostBean.getLostTime() != null ? lostBean.getLostTime() : ""));
        tvDesc.setText(lostBean.getGoodsDesc() != null ? lostBean.getGoodsDesc() : "暂无描述");
        tvStatus.setText(lostBean.getStatusText());
        tvPublisher.setText("发布人：" + (lostBean.getUserName() != null ? lostBean.getUserName() : ""));
        tvContact.setText("联系方式：" + (lostBean.getPhone() != null ? lostBean.getPhone() : "暂无"));
        colorBlock.setBackgroundColor(colors[lostBean.getTypeId() % colors.length]);

        if (lostBean.getStatus() == 3) {
            btnClaim.setEnabled(false);
            btnClaim.setText("已认领完成");
        }
    }

    private void displayFindDetail() {
        if (findBean == null) return;
        tvName.setText(findBean.getGoodsName());
        tvType.setText(findBean.getTypeName());
        tvAddress.setText("捡到地点：" + (findBean.getFindAddress() != null ? findBean.getFindAddress() : ""));
        tvTime.setText("捡到时间：" + (findBean.getFindTime() != null ? findBean.getFindTime() : ""));
        tvDesc.setText(findBean.getGoodsDesc() != null ? findBean.getGoodsDesc() : "暂无描述");
        tvStatus.setText(findBean.getStatusText());
        tvPublisher.setText("发布人：" + (findBean.getUserName() != null ? findBean.getUserName() : ""));
        tvContact.setText("联系方式：" + (findBean.getPhone() != null ? findBean.getPhone() : "暂无"));
        colorBlock.setBackgroundColor(colors[findBean.getTypeId() % colors.length]);

        if (findBean.getStatus() == 3) {
            btnClaim.setEnabled(false);
            btnClaim.setText("已认领完成");
        }
    }

    // ===================== 留言 =====================
    private void loadMessages() {
        int publishType = "lost".equals(type) ? 1 : 2;
        String query = "publishType=" + publishType + "&publishId=" + id;

        HttpUtil.get(ApiService.MESSAGE_LIST, query, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<MessageBean>>(){}.getType();
                        List<MessageBean> list = gson.fromJson(gson.toJson(result.getData()), listType);
                        if (list != null) {
                            messageList = list;
                            runOnUiThread(() -> {
                                messageAdapter = new MessageAdapter(GoodsDetailActivity.this, messageList);
                                rvMessages.setLayoutManager(new LinearLayoutManager(GoodsDetailActivity.this));
                                rvMessages.setAdapter(messageAdapter);
                            });
                        }
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(String error) {
                // 静默
            }
        });
    }

    private void sendMessage(String content) {
        Map<String, Object> params = new HashMap<>();
        params.put("publishType", "lost".equals(type) ? 1 : 2);
        params.put("publishId", id);
        params.put("fromUserId", SpUtil.getLong("userId", 0));
        params.put("content", content);

        btnSend.setEnabled(false);

        HttpUtil.post(ApiService.MESSAGE_ADD, params, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                btnSend.setEnabled(true);
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        etMessage.setText("");
                        Toast.makeText(GoodsDetailActivity.this, "留言成功", Toast.LENGTH_SHORT).show();
                        loadMessages(); // 重新加载
                    } else {
                        Toast.makeText(GoodsDetailActivity.this,
                                result != null ? result.getMsg() : "留言失败", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(GoodsDetailActivity.this, "留言失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String error) {
                btnSend.setEnabled(true);
                Toast.makeText(GoodsDetailActivity.this, "留言失败: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ===================== 认领 =====================
    private void showClaimDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_claim, null);
        EditText etDesc = view.findViewById(R.id.etClaimDesc);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("认领申请")
                .setView(view)
                .setPositiveButton("提交", (d, which) -> {
                    String desc = etDesc.getText().toString().trim();
                    if (desc.isEmpty()) {
                        Toast.makeText(this, "请填写认领描述", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    submitClaim(desc);
                })
                .setNegativeButton("取消", null)
                .create();

        dialog.show();
        dialog.getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                        | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        etDesc.requestFocus();
    }

    private void submitClaim(String desc) {
        Map<String, Object> params = new HashMap<>();
        params.put("publishType", "lost".equals(type) ? 1 : 2);
        params.put("publishId", id);
        params.put("applyUserId", SpUtil.getLong("userId", 0));
        params.put("applyDesc", desc);

        HttpUtil.post(ApiService.CLAIM_SUBMIT, params, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Toast.makeText(GoodsDetailActivity.this, "认领申请已提交，等待发布者确认", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(GoodsDetailActivity.this,
                                result != null ? result.getMsg() : "提交失败", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(GoodsDetailActivity.this, "提交失败", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(GoodsDetailActivity.this, "提交失败: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
