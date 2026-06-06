package com.livraisonexpress.ui.adapter;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<ApiService.MessageDTO> messages = new ArrayList<>();
    private final int currentUserId;

    public MessageAdapter(int currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setMessages(List<ApiService.MessageDTO> newMessages) {
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return messages.size();
            }

            @Override
            public int getNewListSize() {
                return newMessages.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return messages.get(oldItemPosition).id == newMessages.get(newItemPosition).id;
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                ApiService.MessageDTO oldMsg = messages.get(oldItemPosition);
                ApiService.MessageDTO newMsg = newMessages.get(newItemPosition);
                return oldMsg.content.equals(newMsg.content) && oldMsg.isUrgence == newMsg.isUrgence;
            }
        });

        messages.clear();
        messages.addAll(newMessages);
        diffResult.dispatchUpdatesTo(this);
    }

    public void addMessage(ApiService.MessageDTO msg) {
        messages.add(msg);
        notifyItemInserted(messages.size() - 1);
    }

    @Override
    public int getItemViewType(int position) {
        ApiService.MessageDTO msg = messages.get(position);
        if (msg.isUrgence) return 2;
        return msg.senderId == currentUserId ? 1 : 0;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ApiService.MessageDTO msg = messages.get(position);
        int type = getItemViewType(position);

        holder.tvMessage.setText(msg.content);
        holder.tvTime.setText(msg.timestamp != null ? msg.timestamp : "");

        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) holder.cardMessage.getLayoutParams();

        if (type == 1) {
            params.gravity = Gravity.END;
            holder.cardMessage.setCardBackgroundColor(Color.parseColor("#1976D2"));
            holder.tvMessage.setTextColor(Color.WHITE);
            holder.tvTime.setTextColor(Color.parseColor("#B3FFFFFF"));
            holder.ivUrgence.setVisibility(View.GONE);
        } else if (type == 2) {
            params.gravity = Gravity.START;
            holder.cardMessage.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.tvMessage.setTextColor(Color.parseColor("#D32F2F"));
            holder.tvTime.setTextColor(Color.parseColor("#D32F2F"));
            holder.ivUrgence.setVisibility(View.VISIBLE);
        } else {
            params.gravity = Gravity.START;
            holder.cardMessage.setCardBackgroundColor(Color.parseColor("#E0E0E0"));
            holder.tvMessage.setTextColor(Color.parseColor("#212121"));
            holder.tvTime.setTextColor(Color.parseColor("#757575"));
            holder.ivUrgence.setVisibility(View.GONE);
        }

        holder.cardMessage.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        CardView cardMessage;
        LinearLayout llMessageContainer;
        TextView tvMessage, tvTime;
        ImageView ivUrgence;

        MessageViewHolder(View itemView) {
            super(itemView);
            cardMessage = itemView.findViewById(R.id.cardMessage);
            llMessageContainer = itemView.findViewById(R.id.llMessageContainer);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            ivUrgence = itemView.findViewById(R.id.ivUrgence);
        }
    }
}
