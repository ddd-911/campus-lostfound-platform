package com.lostfound.android.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.lostfound.android.R;
import com.lostfound.android.bean.ClaimBean;

import java.util.List;

public class ClaimAdapter extends RecyclerView.Adapter<ClaimAdapter.ViewHolder> {

    public interface OnAuditListener {
        void onApprove(long claimId);
        void onReject(long claimId);
    }

    private Context context;
    private List<ClaimBean> list;
    private boolean showAuditButtons; // true=收到的申请（可审核）, false=我的认领（仅查看）
    private OnAuditListener auditListener;

    public ClaimAdapter(Context context, List<ClaimBean> list, boolean showAuditButtons) {
        this.context = context;
        this.list = list;
        this.showAuditButtons = showAuditButtons;
    }

    public void setOnAuditListener(OnAuditListener listener) {
        this.auditListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_claim, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClaimBean bean = list.get(position);

        // 物品名称
        holder.tvGoodsName.setText(bean.getGoodsName() != null ? bean.getGoodsName() : "未知物品");

        // 状态标签
        String statusText = bean.getCheckStatusText();
        switch (bean.getCheckStatus()) {
            case 0: // 待确认
                holder.tvStatus.setText("待确认");
                holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.warning));
                break;
            case 1: // 已通过
                holder.tvStatus.setText("已通过 ✓");
                holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.success));
                break;
            case 2: // 已驳回
                holder.tvStatus.setText("已驳回 ✗");
                holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.danger));
                break;
            default:
                holder.tvStatus.setText("未知");
                holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.info));
        }

        // 类型（失物/拾物）
        if (bean.getPublishType() == 1) {
            holder.tvPublishType.setText("失物");
            holder.tvPublishType.setBackgroundColor(ContextCompat.getColor(context, R.color.danger));
        } else {
            holder.tvPublishType.setText("拾物");
            holder.tvPublishType.setBackgroundColor(ContextCompat.getColor(context, R.color.success));
        }

        // 申请人
        holder.tvApplicant.setText(bean.getApplyUserName() != null ? bean.getApplyUserName() : "未知用户");

        // 申请说明
        holder.tvDesc.setText(bean.getApplyDesc() != null ? bean.getApplyDesc() : "无说明");

        // 时间
        holder.tvTime.setText(bean.getCreateTime() != null ? bean.getCreateTime() : "");

        // 审核按钮
        if (showAuditButtons && bean.getCheckStatus() == 0) {
            holder.layoutButtons.setVisibility(View.VISIBLE);

            final long claimId = bean.getId();

            holder.btnApprove.setOnClickListener(v -> {
                if (auditListener != null) auditListener.onApprove(claimId);
            });
            holder.btnReject.setOnClickListener(v -> {
                if (auditListener != null) auditListener.onReject(claimId);
            });
        } else {
            holder.layoutButtons.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvGoodsName, tvStatus, tvPublishType, tvApplicant, tvDesc, tvTime;
        LinearLayout layoutButtons;
        Button btnApprove, btnReject;

        ViewHolder(View itemView) {
            super(itemView);
            tvGoodsName = itemView.findViewById(R.id.tvGoodsName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPublishType = itemView.findViewById(R.id.tvPublishType);
            tvApplicant = itemView.findViewById(R.id.tvApplicant);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvTime = itemView.findViewById(R.id.tvTime);
            layoutButtons = itemView.findViewById(R.id.layoutButtons);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
