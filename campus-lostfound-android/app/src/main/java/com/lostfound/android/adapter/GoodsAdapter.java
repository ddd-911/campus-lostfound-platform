package com.lostfound.android.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.lostfound.android.R;
import com.lostfound.android.bean.FindGoodsBean;
import com.lostfound.android.bean.LostGoodsBean;

import java.util.List;

public class GoodsAdapter extends RecyclerView.Adapter<GoodsAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(int position, long id, String type);
    }

    private Context context;
    private List<?> list;
    private String itemType; // "lost" or "find"
    private OnItemClickListener listener;
    private int[] colors = {0xFF409EFF, 0xFF67C23A, 0xFFE6A23C, 0xFFF56C6C, 0xFF909399, 0xFFB37FEB};

    public GoodsAdapter(Context context, List<?> list, String itemType) {
        this.context = context;
        this.list = list;
        this.itemType = itemType;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_goods, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object item = list.get(position);
        String name = "", address = "", time = "", typeName = "", statusText = "";
        int status = 0, typeId = 0;
        long id = 0;

        if (item instanceof LostGoodsBean) {
            LostGoodsBean b = (LostGoodsBean) item;
            name = b.getGoodsName();
            address = b.getLostAddress();
            time = b.getLostTime();
            typeName = b.getTypeName();
            status = b.getStatus();
            statusText = b.getStatusText();
            typeId = b.getTypeId();
            id = b.getId();
        } else if (item instanceof FindGoodsBean) {
            FindGoodsBean b = (FindGoodsBean) item;
            name = b.getGoodsName();
            address = b.getFindAddress();
            time = b.getFindTime();
            typeName = b.getTypeName();
            status = b.getStatus();
            statusText = b.getStatusText();
            typeId = b.getTypeId();
            id = b.getId();
        }

        holder.tvName.setText(name);
        holder.tvAddress.setText(address);
        holder.tvTime.setText(time);
        holder.tvType.setText(typeName);

        // 状态标签
        String statusLabel = itemType.equals("lost") ? "失物" : "拾物";
        holder.tvStatus.setText(statusLabel);
        holder.tvStatus.setBackgroundColor(
                itemType.equals("lost") ? ContextCompat.getColor(context, R.color.danger)
                        : ContextCompat.getColor(context, R.color.success));

        // 状态文本
        holder.tvStatusText.setText(statusText);
        int statusColor;
        switch (status) {
            case 0: statusColor = ContextCompat.getColor(context, R.color.info); break;
            case 1: statusColor = ContextCompat.getColor(context, R.color.primary); break;
            case 2: statusColor = ContextCompat.getColor(context, R.color.danger); break;
            case 3: statusColor = ContextCompat.getColor(context, R.color.success); break;
            default: statusColor = ContextCompat.getColor(context, R.color.info);
        }
        holder.tvStatusText.setTextColor(statusColor);

        // 颜色块
        holder.colorBlock.setBackgroundColor(colors[typeId % colors.length]);

        long finalId = id;
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position, finalId, itemType);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        View colorBlock;
        TextView tvName, tvAddress, tvTime, tvType, tvStatus, tvStatusText;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            colorBlock = itemView.findViewById(R.id.colorBlock);
            tvName = itemView.findViewById(R.id.tvGoodsName);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvType = itemView.findViewById(R.id.tvType);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvStatusText = itemView.findViewById(R.id.tvStatusText);
        }
    }
}
