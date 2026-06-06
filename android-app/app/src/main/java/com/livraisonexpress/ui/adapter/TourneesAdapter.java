package com.livraisonexpress.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TourneesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private final List<Object> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ApiService.LivraisonDTO livraison);
    }

    public TourneesAdapter(Map<String, List<ApiService.LivraisonDTO>> groupedData, OnItemClickListener listener) {
        this.listener = listener;
        for (Map.Entry<String, List<ApiService.LivraisonDTO>> entry : groupedData.entrySet()) {
            items.add(entry.getKey());
            items.addAll(entry.getValue());
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_header_city, parent, false);
            return new HeaderViewHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livraison, parent, false);
            return new ItemViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == TYPE_HEADER) {
            String city = (String) items.get(position);
            ((HeaderViewHolder) holder).tvCityName.setText("Ville: " + (city != null ? city : "Inconnue"));
        } else {
            ApiService.LivraisonDTO livraison = (ApiService.LivraisonDTO) items.get(position);
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            itemHolder.tvOrderNumber.setText("Ordre #" + livraison.commandeNumero);
            itemHolder.tvClientName.setText(livraison.clientNom);
            itemHolder.tvLivreurName.setText(""); // Non présent dans LivraisonDTO, laissé vide pour l'instant
            itemHolder.tvAmount.setText(livraison.montant + " TND");
            itemHolder.tvStatus.setText(livraison.statut);

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(livraison);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCityName;
        HeaderViewHolder(View itemView) {
            super(itemView);
            tvCityName = itemView.findViewById(R.id.tvCityName);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvClientName, tvLivreurName, tvAmount, tvStatus;
        ItemViewHolder(View itemView) {
            super(itemView);
            tvOrderNumber = itemView.findViewById(R.id.tvOrderNumber);
            tvClientName = itemView.findViewById(R.id.tvClientName);
            tvLivreurName = itemView.findViewById(R.id.tvLivreurName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
