package com.livraisonexpress.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;
import com.livraisonexpress.api.RetrofitClient;
import com.livraisonexpress.manager.SessionManager;
import com.livraisonexpress.ui.adapter.ArticleAdapter;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LivraisonDetailActivity extends AppCompatActivity {

    private int livraisonId;
    private boolean isLivreurRole;
    private SessionManager sessionManager;
    private ApiService.LivraisonDetailDTO currentDetail;

    private TextView tvOrderBadge, tvClientName, tvClientPhone, tvClientAddress, tvTotalAmount;
    private TextView tvLivreurInfoName, tvLivreurInfoStatus;
    private Button btnCall, btnWhatsApp, btnMaps, btnConfirmStatus;
    private RecyclerView rvArticles;
    private CardView cardLivreur, cardActions;
    private RadioGroup rgStatus;
    private RadioButton rbLivre, rbEchec;
    private EditText etRemark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_livraison_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        sessionManager = SessionManager.getInstance(this);
        livraisonId = getIntent().getIntExtra("LIVRAISON_ID", -1);
        String role = sessionManager.getUserRole();
        isLivreurRole = "LIVREUR".equals(role) || "ROLE_LIVREUR".equals(role);

        initViews();
        loadDetail();
    }

    private void initViews() {
        tvOrderBadge = findViewById(R.id.tvOrderBadge);
        tvClientName = findViewById(R.id.tvClientName);
        tvClientPhone = findViewById(R.id.tvClientPhone);
        tvClientAddress = findViewById(R.id.tvClientAddress);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);

        tvLivreurInfoName = findViewById(R.id.tvLivreurInfoName);
        tvLivreurInfoStatus = findViewById(R.id.tvLivreurInfoStatus);

        btnCall = findViewById(R.id.btnCall);
        btnWhatsApp = findViewById(R.id.btnWhatsApp);
        btnMaps = findViewById(R.id.btnMaps);
        btnConfirmStatus = findViewById(R.id.btnConfirmStatus);

        rvArticles = findViewById(R.id.rvArticles);
        rvArticles.setLayoutManager(new LinearLayoutManager(this));

        cardLivreur = findViewById(R.id.cardLivreur);
        cardActions = findViewById(R.id.cardActions);

        rgStatus = findViewById(R.id.rgStatus);
        rbLivre = findViewById(R.id.rbLivre);
        rbEchec = findViewById(R.id.rbEchec);
        etRemark = findViewById(R.id.etRemark);

        if (isLivreurRole) {
            cardLivreur.setVisibility(View.GONE);
            cardActions.setVisibility(View.VISIBLE);
        } else {
            cardLivreur.setVisibility(View.VISIBLE);
            cardActions.setVisibility(View.GONE);
        }

        rgStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbEchec) {
                etRemark.setVisibility(View.VISIBLE);
            } else {
                etRemark.setVisibility(View.GONE);
            }
        });

        btnCall.setOnClickListener(v -> {
            if (currentDetail != null && currentDetail.client != null) {
                String phone = currentDetail.client.get("telephone");
                if (phone != null) {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)));
                }
            }
        });

        btnWhatsApp.setOnClickListener(v -> {
            if (currentDetail != null && currentDetail.client != null) {
                String phone = currentDetail.client.get("telephone");
                if (phone != null) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + phone)));
                }
            }
        });

        btnMaps.setOnClickListener(v -> {
            if (currentDetail != null && currentDetail.client != null) {
                String address = currentDetail.client.get("adresse");
                if (address != null) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address))));
                }
            }
        });

        btnConfirmStatus.setOnClickListener(v -> submitStatusUpdate());
    }

    private void loadDetail() {
        if (livraisonId == -1) return;
        String token = "Bearer " + sessionManager.getToken();
        RetrofitClient.getInstance().getApi().getLivraisonDetail(token, livraisonId)
                .enqueue(new Callback<ApiService.ApiResponse<ApiService.LivraisonDetailDTO>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<ApiService.LivraisonDetailDTO>> call,
                                   Response<ApiService.ApiResponse<ApiService.LivraisonDetailDTO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    currentDetail = response.body().data;
                    bindData();
                } else {
                    Toast.makeText(LivraisonDetailActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ApiService.ApiResponse<ApiService.LivraisonDetailDTO>> call, Throwable t) {
                Toast.makeText(LivraisonDetailActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void bindData() {
        if (currentDetail.commande != null) {
            String num = currentDetail.commande.get("numero") != null ? currentDetail.commande.get("numero").toString() : "";
            tvOrderBadge.setText("#CMD-" + num);

            String statut = currentDetail.commande.get("statut") != null ? currentDetail.commande.get("statut").toString() : "";
            switch (statut) {
                case "LIVRE":
                    tvOrderBadge.setBackgroundColor(Color.parseColor("#4CAF50"));
                    break;
                case "ECHEC":
                    tvOrderBadge.setBackgroundColor(Color.parseColor("#F44336"));
                    break;
                default:
                    tvOrderBadge.setBackgroundColor(Color.parseColor("#FF9800"));
                    break;
            }

            String amount = currentDetail.commande.get("montantTotal") != null ? currentDetail.commande.get("montantTotal").toString() : "0.0";
            tvTotalAmount.setText(amount + " TND");

            try {
                List<Map<String, Object>> articles = (List<Map<String, Object>>) currentDetail.commande.get("articles");
                if (articles != null) {
                    rvArticles.setAdapter(new ArticleAdapter(articles));
                }
            } catch (Exception ignored) {}
        }

        if (currentDetail.client != null) {
            tvClientName.setText(currentDetail.client.get("nom") != null ? currentDetail.client.get("nom") : "");
            tvClientPhone.setText(currentDetail.client.get("telephone") != null ? currentDetail.client.get("telephone") : "");
            tvClientAddress.setText(currentDetail.client.get("adresse") != null ? currentDetail.client.get("adresse") : "");
        }

        if (currentDetail.livreur != null) {
            tvLivreurInfoName.setText(currentDetail.livreur.get("nom") != null ? currentDetail.livreur.get("nom") : "");
            tvLivreurInfoStatus.setText(currentDetail.livreur.get("statut") != null ? currentDetail.livreur.get("statut") : "");
        }
    }

    private void submitStatusUpdate() {
        int checkedId = rgStatus.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Sélectionnez un statut", Toast.LENGTH_SHORT).show();
            return;
        }

        String newStatus = checkedId == R.id.rbLivre ? "LIVRE" : "ECHEC";
        String remark = etRemark.getText().toString().trim();

        if ("ECHEC".equals(newStatus) && remark.isEmpty()) {
            Toast.makeText(this, "Remarque obligatoire pour un échec", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService.StatusUpdateRequest request = new ApiService.StatusUpdateRequest();
        request.newStatus = newStatus;
        request.remark = remark;

        String token = "Bearer " + sessionManager.getToken();
        RetrofitClient.getInstance().getApi().updateStatus(token, livraisonId, request)
                .enqueue(new Callback<ApiService.ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<Void>> call, Response<ApiService.ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(LivraisonDetailActivity.this, "Mis à jour", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(LivraisonDetailActivity.this, "Erreur mise à jour", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ApiService.ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(LivraisonDetailActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
