package com.livraisonexpress.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;
import com.livraisonexpress.api.RetrofitClient;
import com.livraisonexpress.manager.SessionManager;
import com.livraisonexpress.ui.LivraisonDetailActivity;
import com.livraisonexpress.ui.adapter.TourneesAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TourneesFragment extends Fragment {

    private RecyclerView recyclerView;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tournees, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        sessionManager = SessionManager.getInstance(getContext());
        loadData();
        return view;
    }

    private void loadData() {
        String token = "Bearer " + sessionManager.getToken();
        RetrofitClient.getInstance().getApi().getLivraisons(token, 0, 100, null, null, null)
                .enqueue(new Callback<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>> call,
                                   Response<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    List<ApiService.LivraisonDTO> livraisons = response.body().data;
                    Map<String, List<ApiService.LivraisonDTO>> groupedData = new HashMap<>();

                    for (ApiService.LivraisonDTO dto : livraisons) {
                        String ville = dto.ville != null ? dto.ville : "Inconnue";
                        if (!groupedData.containsKey(ville)) {
                            groupedData.put(ville, new ArrayList<>());
                        }
                        groupedData.get(ville).add(dto);
                    }

                    TourneesAdapter adapter = new TourneesAdapter(groupedData, livraison -> {
                        Intent intent = new Intent(getContext(), LivraisonDetailActivity.class);
                        intent.putExtra("LIVRAISON_ID", livraison.id);
                        startActivity(intent);
                    });
                    recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Erreur de chargement", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
