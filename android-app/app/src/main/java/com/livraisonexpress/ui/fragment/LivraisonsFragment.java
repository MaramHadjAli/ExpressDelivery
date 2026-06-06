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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;
import com.livraisonexpress.api.RetrofitClient;
import com.livraisonexpress.manager.SessionManager;
import com.livraisonexpress.ui.LivraisonDetailActivity;
import com.livraisonexpress.ui.adapter.LivraisonsAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LivraisonsFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_livraisons, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        sessionManager = SessionManager.getInstance(getContext());

        swipeRefresh.setOnRefreshListener(this::loadData);

        swipeRefresh.setRefreshing(true);
        loadData();

        return view;
    }

    private void loadData() {
        String token = "Bearer " + sessionManager.getToken();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        RetrofitClient.getInstance().getApi().getLivraisons(token, 0, 100, today, null, null)
                .enqueue(new Callback<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>> call,
                                   Response<ApiService.ApiResponse<List<ApiService.LivraisonDTO>>> response) {
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    List<ApiService.LivraisonDTO> livraisons = response.body().data;

                    LivraisonsAdapter adapter = new LivraisonsAdapter(livraisons, livraison -> {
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
                swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
