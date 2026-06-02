package com.lostfound.android.activity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.app.DatePickerDialog;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lostfound.android.R;
import com.lostfound.android.bean.GoodsTypeBean;
import com.lostfound.android.network.ApiService;
import com.lostfound.android.network.HttpUtil;
import com.lostfound.android.network.Result;
import com.lostfound.android.util.SpUtil;

import java.lang.reflect.Type;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PublishLostActivity extends AppCompatActivity {

    private EditText etName, etAddress, etTime, etDesc, etContact;
    private Spinner spType;
    private Button btnSubmit;
    private Gson gson = new Gson();

    // 类型缓存
    private List<GoodsTypeBean> typeList;
    private int[] typeIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_lost);

        initViews();
        loadTypes();
        setupTimePicker();
    }

    private void initViews() {
        etName = findViewById(R.id.etGoodsName);
        etAddress = findViewById(R.id.etAddress);
        etTime = findViewById(R.id.etTime);
        etDesc = findViewById(R.id.etDesc);
        etContact = findViewById(R.id.etContact);
        spType = findViewById(R.id.spType);
        btnSubmit = findViewById(R.id.btnSubmit);

        // 预填联系方式
        String phone = SpUtil.getString("phone", "");
        if (!phone.isEmpty()) {
            etContact.setText(phone);
        }

        btnSubmit.setOnClickListener(v -> doPublish());
    }

    private void loadTypes() {
        HttpUtil.get(ApiService.TYPE_LIST, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Type listType = new TypeToken<List<GoodsTypeBean>>(){}.getType();
                        typeList = gson.fromJson(gson.toJson(result.getData()), listType);
                        if (typeList != null && !typeList.isEmpty()) {
                            typeIds = new int[typeList.size()];
                            String[] names = new String[typeList.size()];
                            for (int i = 0; i < typeList.size(); i++) {
                                names[i] = typeList.get(i).getTypeName();
                                typeIds[i] = typeList.get(i).getId();
                            }
                            spType.setAdapter(new ArrayAdapter<>(PublishLostActivity.this,
                                    android.R.layout.simple_spinner_item, names));
                        }
                    }
                } catch (Exception ignored) {}
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(PublishLostActivity.this, "加载分类失败", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTimePicker() {
        etTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                // LocalDateTime 需要 ISO 格式: yyyy-MM-ddTHH:mm:ss
                etTime.setText(String.format("%04d-%02d-%02dT00:00:00", year, month + 1, dayOfMonth));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void doPublish() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "请输入物品名称", Toast.LENGTH_SHORT).show();
            return;
        }

        int typePosition = spType.getSelectedItemPosition();
        int typeId = (typeIds != null && typePosition < typeIds.length) ? typeIds[typePosition] : 1;

        Map<String, Object> params = new HashMap<>();
        params.put("goodsName", name);
        params.put("typeId", typeId);
        params.put("lostAddress", etAddress.getText().toString().trim());
        params.put("lostTime", etTime.getText().toString().trim());
        params.put("goodsDesc", etDesc.getText().toString().trim());
        params.put("phone", etContact.getText().toString().trim());
        params.put("userId", SpUtil.getLong("userId", 0));
        params.put("status", 0);

        btnSubmit.setEnabled(false);
        btnSubmit.setText("提交中...");

        HttpUtil.post(ApiService.LOST_PUBLISH, params, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("提交发布");
                try {
                    Result result = gson.fromJson(response, Result.class);
                    if (result != null && result.isSuccess()) {
                        Toast.makeText(PublishLostActivity.this, "发布成功，等待管理员审核", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(PublishLostActivity.this,
                                result != null ? result.getMsg() : "发布失败", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(PublishLostActivity.this, "发布失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String error) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("提交发布");
                Toast.makeText(PublishLostActivity.this, "发布失败: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
