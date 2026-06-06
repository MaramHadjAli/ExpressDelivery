package com.livraisonexpress.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;

import java.util.List;

public class LivraisonsAdapter extends RecyclerView.Adapter<LivraisonsAdapter.ViewHolder> {

    private final List<ApiService.LivraisonDTO> items;
    private final OnLivraisonClickListener listener;

    public interface OnLivraisonClickListener {
        void onLivraisonClick(ApiService.LivraisonDTO livraison);
    }

    public LivraisonsAdapter(List<ApiService.LivraisonDTO> items, OnLivraisonClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_livraison_livreur, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ApiService.LivraisonDTO livraison = items.get(position);

        holder.tvOrderNumber.setText("Ordre #" + livraison.commandeNumero);
        holder.tvClientName.setText(livraison.clientNom);
        holder.tvCityPhone.setText((livraison.ville != null ? livraison.ville : "Inconnue") + " - +216 XX *** **");
        holder.tvAmount.setText(livraison.montant + " TND");

        String statut = livraison.statut != null ? livraison.statut : "";
        holder.tvStatus.setText(statut);

        switch (statut) {
            case "ASSIGNE":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FF9800"));
                break;
            case "EN_ROUTE":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#2196F3"));
                break;
            case "LIVRE":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50"));
                break;
            case "ECHEC":
                holder.tvStatus.setBackgroundColor(Color.parseColor("#F44336"));
                break;
            default:
                holder.tvStatus.setBackgroundColor(Color.parseColor("#9E9E9E"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onLivraisonClick(livraison);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvClientName, tvCityPhone, tvStatus, tvPayment, tvAmount;

        ViewHolder(View itemView) {
            super(itemView);
            tvOrderNumber = itemView.findViewById(R.id.tvOrderNumber);
            tvClientName = itemView.findViewById(R.id.tvClientName);
            tvCityPhone = itemView.findViewById(R.id.tvCityPhone);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPayment = itemView.findViewById(R.id.tvPayment);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
