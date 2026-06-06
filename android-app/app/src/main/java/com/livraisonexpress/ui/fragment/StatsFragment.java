package com.livraisonexpress.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatsFragment extends Fragment {

    private TextView tv_total, tv_pending, tv_issues, tv_progress;
    private ProgressBar pb_progress;
    private RecyclerView rv_cities;
    private CityStatAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        initViews(view);
        loadData();
        return view;
    }

    private void initViews(View view) {
        tv_total = view.findViewById(R.id.tv_total);
        tv_pending = view.findViewById(R.id.tv_pending);
        tv_issues = view.findViewById(R.id.tv_issues);
        tv_progress = view.findViewById(R.id.tv_progress);
        pb_progress = view.findViewById(R.id.pb_progress);
        rv_cities = view.findViewById(R.id.rv_cities);

        rv_cities.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CityStatAdapter();
        rv_cities.setAdapter(adapter);
    }

    private void loadData() {
        String token = "Bearer " + SessionManager.getInstance(getContext()).getToken();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        RetrofitClient.getInstance().getApi().getDashboardStats(token, today)
                .enqueue(new Callback<ApiService.ApiResponse<ApiService.StatsDTO>>() {
                    @Override
                    public void onResponse(Call<ApiService.ApiResponse<ApiService.StatsDTO>> call, Response<ApiService.ApiResponse<ApiService.StatsDTO>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                            ApiService.StatsDTO stats = response.body().data;
                            updateUI(stats);
                        } else {
                            showError();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiService.ApiResponse<ApiService.StatsDTO>> call, Throwable t) {
                        showError();
                    }
                });
    }

    private void updateUI(ApiService.StatsDTO stats) {
        tv_total.setText(String.valueOf(stats.totalLivraisons));
        tv_pending.setText(String.valueOf(stats.enCours));
        tv_issues.setText(String.valueOf(stats.problemes));

        int percent = stats.totalLivraisons > 0 ? (stats.livrees * 100 / stats.totalLivraisons) : 0;
        tv_progress.setText(stats.livrees + " / " + stats.totalLivraisons + " livrées (" + percent + "%)");
        pb_progress.setProgress(percent);

        if (stats.parVille != null) {
            adapter.setCities(stats.parVille);
        }
    }

    private void showError() {
        if (getContext() != null) {
            Toast.makeText(getContext(), "Erreur de chargement", Toast.LENGTH_SHORT).show();
        }
    }

    private static class CityStatAdapter extends RecyclerView.Adapter<CityStatAdapter.ViewHolder> {
        private final List<ApiService.CityStatDTO> cities = new ArrayList<>();

        public void setCities(List<ApiService.CityStatDTO> list) {
            cities.clear();
            cities.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_city_stat, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ApiService.CityStatDTO city = cities.get(position);
            holder.tv_city_name.setText("📍 " + (city.ville != null ? city.ville : "Inconnue"));
            holder.tv_city_details.setText(city.total + " commandes · " + city.livrees + " livrées");
            int percent = city.total > 0 ? (city.livrees * 100 / city.total) : 0;
            holder.pb_city_progress.setProgress(percent);
        }

        @Override
        public int getItemCount() {
            return cities.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tv_city_name, tv_city_details;
            ProgressBar pb_city_progress;
            ViewHolder(View v) {
                super(v);
                tv_city_name = v.findViewById(R.id.tv_city_name);
                tv_city_details = v.findViewById(R.id.tv_city_details);
                pb_city_progress = v.findViewById(R.id.pb_city_progress);
            }
        }
    }
}
