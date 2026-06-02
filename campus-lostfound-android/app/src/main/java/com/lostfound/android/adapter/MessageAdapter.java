package com.lostfound.android.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lostfound.android.R;
import com.lostfound.android.bean.MessageBean;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private Context context;
    private List<MessageBean> list;

    public MessageAdapter(Context context, List<MessageBean> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MessageBean msg = list.get(position);
        holder.tvUser.setText(msg.getFromUserName());
        holder.tvTime.setText(msg.getCreateTime());
        holder.tvContent.setText(msg.getContent());

        // 头像首字母
        String name = msg.getFromUserName();
        String avatarText = name.length() > 0 ? name.substring(0, 1) : "?";
        holder.tvAvatar.setText(avatarText);
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvUser, tvTime, tvContent;

        ViewHolder(View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvUser = itemView.findViewById(R.id.tvUserName);
            tvTime = itemView.findViewById(R.id.tvMsgTime);
            tvContent = itemView.findViewById(R.id.tvMsgContent);
        }
    }
}
