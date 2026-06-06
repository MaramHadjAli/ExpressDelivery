package com.livraisonexpress.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.livraisonexpress.R;
import com.livraisonexpress.api.ApiService;
import com.livraisonexpress.api.RetrofitClient;
import com.livraisonexpress.manager.SessionManager;
import com.livraisonexpress.manager.WebSocketManager;
import com.livraisonexpress.ui.adapter.MessageAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private int targetUserId;
    private int commandeId;
    private boolean isUrgenceMode;

    private RecyclerView recyclerView;
    private EditText inputMsg;
    private ImageButton btnSend;
    private MessageAdapter adapter;
    private SessionManager sessionManager;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        targetUserId = getIntent().getIntExtra("TARGET_USER_ID", -1);
        commandeId = getIntent().getIntExtra("COMMANDE_ID", -1);
        isUrgenceMode = getIntent().getBooleanExtra("IS_URGENCE", false);

        sessionManager = SessionManager.getInstance(this);
        gson = new Gson();

        initViews();
        loadHistory();
    }

    private void initViews() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setReverseLayout(false);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new MessageAdapter(sessionManager.getUserId());
        recyclerView.setAdapter(adapter);

        inputMsg = findViewById(R.id.inputMsg);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> sendMessage());

        TextView tvContactName = findViewById(R.id.tvContactName);
        tvContactName.setText(isUrgenceMode ? "Alerte Urgence" : "Chat");
    }

    private void loadHistory() {
        if (commandeId == -1) return;
        String token = "Bearer " + sessionManager.getToken();
        RetrofitClient.getInstance().getApi().getMessages(token, commandeId).enqueue(new Callback<ApiService.ApiResponse<List<ApiService.MessageDTO>>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<List<ApiService.MessageDTO>>> call, Response<ApiService.ApiResponse<List<ApiService.MessageDTO>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().data != null) {
                    adapter.setMessages(response.body().data);
                    if (adapter.getItemCount() > 0) {
                        recyclerView.scrollToPosition(adapter.getItemCount() - 1);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiService.ApiResponse<List<ApiService.MessageDTO>>> call, Throwable t) {
                Toast.makeText(ChatActivity.this, "Erreur chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    private void sendMessage() {
        String text = inputMsg.getText().toString().trim();
        if (text.isEmpty()) return;

        ApiService.MessageDTO localMsg = new ApiService.MessageDTO();
        localMsg.id = System.currentTimeMillis();
        localMsg.senderId = sessionManager.getUserId();
        localMsg.receiverId = targetUserId;
        localMsg.commandeId = commandeId;
        localMsg.content = text;
        localMsg.isUrgence = isUrgenceMode;
        localMsg.timestamp = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());

        adapter.addMessage(localMsg);
        inputMsg.setText("");
        recyclerView.scrollToPosition(adapter.getItemCount() - 1);

        WebSocketManager.getInstance().sendMessage("/app/chat.sendMessage", localMsg);
    }
}
