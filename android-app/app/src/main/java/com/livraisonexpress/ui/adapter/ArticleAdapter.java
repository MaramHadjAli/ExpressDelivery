package com.livraisonexpress.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;

import java.util.List;
import java.util.Map;

public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.ViewHolder> {

    private final List<Map<String, Object>> items;

    public ArticleAdapter(List<Map<String, Object>> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_article, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map<String, Object> article = items.get(position);

        String desc = article.get("designation") != null ? article.get("designation").toString() : "Article inconnu";
        String qty = article.get("quantite") != null ? article.get("quantite").toString() : "1";
        String price = article.get("prix") != null ? article.get("prix").toString() : "0.0";

        holder.tvDesignation.setText(desc);
        holder.tvQuantity.setText("x" + qty);
        holder.tvPrice.setText(price + " TND");
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDesignation, tvQuantity, tvPrice;
        ViewHolder(View itemView) {
            super(itemView);
            tvDesignation = itemView.findViewById(R.id.tvDesignation);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}
