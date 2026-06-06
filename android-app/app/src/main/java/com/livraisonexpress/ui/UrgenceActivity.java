package com.livraisonexpress.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.livraisonexpress.R;
import com.livraisonexpress.manager.WebSocketManager;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UrgenceActivity extends AppCompatActivity {

    private int livraisonId;
    private String commandeNumero;
    private String clientName;
    private String clientPhone;

    private TextView tv_cmd, tv_client, tv_phone;
    private RadioGroup rg_motif;
    private TextInputEditText et_details;
    private Button btn_send_urgence;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_urgence);

        livraisonId = getIntent().getIntExtra("livraisonId", -1);
        commandeNumero = getIntent().getStringExtra("commandeNumero");
        clientName = getIntent().getStringExtra("clientName");
        clientPhone = getIntent().getStringExtra("clientPhone");

        initViews();
    }

    private void initViews() {
        tv_cmd = findViewById(R.id.tv_cmd);
        tv_client = findViewById(R.id.tv_client);
        tv_phone = findViewById(R.id.tv_phone);
        rg_motif = findViewById(R.id.rg_motif);
        et_details = findViewById(R.id.et_details);
        btn_send_urgence = findViewById(R.id.btn_send_urgence);

        tv_cmd.setText("Commande: " + (commandeNumero != null ? commandeNumero : "Inconnue"));
        tv_client.setText("Client: " + (clientName != null ? clientName : "Inconnu"));
        tv_phone.setText("Tél: " + (clientPhone != null ? clientPhone : "Inconnu"));

        btn_send_urgence.setOnClickListener(v -> sendUrgence());
    }

    private void sendUrgence() {
        int selectedId = rg_motif.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Veuillez sélectionner un motif", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(selectedId);
        String typeAlerte = rb.getText().toString();
        String details = et_details.getText() != null ? et_details.getText().toString() : "";
        String timestamp = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).format(new Date());

        Map<String, Object> payload = new HashMap<>();
        payload.put("livraisonId", livraisonId);
        payload.put("typeAlerte", typeAlerte);
        payload.put("commandeNumero", commandeNumero);
        payload.put("clientPhone", clientPhone);
        payload.put("details", details);
        payload.put("timestamp", timestamp);

        if (WebSocketManager.getInstance().isConnected()) {
            WebSocketManager.getInstance().sendMessage("/app/alerte.sendUrgence", payload);
            Snackbar.make(findViewById(android.R.id.content), "Alerte envoyée au contrôleur", Snackbar.LENGTH_LONG)
                    .addCallback(new Snackbar.Callback() {
                        @Override
                        public void onDismissed(Snackbar transientBottomBar, int event) {
                            super.onDismissed(transientBottomBar, event);
                            finish();
                        }
                    }).show();
        } else {
            saveOfflineAlert(payload);
            Toast.makeText(this, "Hors-ligne : alerte en attente de sync", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void saveOfflineAlert(Map<String, Object> payload) {
        SharedPreferences prefs = getSharedPreferences("LivraisonExpress_Prefs", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String existingAlerts = prefs.getString("pending_alerts", "[]");
        Type type = new TypeToken<List<Map<String, Object>>>() {}.getType();
        List<Map<String, Object>> alertsList = gson.fromJson(existingAlerts, type);

        if (alertsList == null) {
            alertsList = new ArrayList<>();
        }
        alertsList.add(payload);

        prefs.edit().putString("pending_alerts", gson.toJson(alertsList)).apply();
    }
}
