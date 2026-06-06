package com.livraisonexpress.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.livraisonexpress.R;
import com.livraisonexpress.manager.SessionManager;
import com.livraisonexpress.ui.fragment.LivraisonsFragment;
import com.livraisonexpress.ui.fragment.MessagesFragment;
import com.livraisonexpress.ui.fragment.ProfilFragment;
import com.livraisonexpress.ui.fragment.TourneesFragment;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = SessionManager.getInstance(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        findViewById(R.id.btn_nav_tournees).setOnClickListener(v -> loadFragment(new TourneesFragment()));
        findViewById(R.id.btn_nav_livraisons).setOnClickListener(v -> loadFragment(new LivraisonsFragment()));
        findViewById(R.id.btn_nav_messages).setOnClickListener(v -> loadFragment(new MessagesFragment()));
        findViewById(R.id.btn_nav_profil).setOnClickListener(v -> loadFragment(new ProfilFragment()));

        String role = sessionManager.getUserRole();
        if ("LIVREUR".equals(role) || "ROLE_LIVREUR".equals(role)) {
            loadFragment(new LivraisonsFragment());
            findViewById(R.id.btn_nav_tournees).setVisibility(View.GONE);
        } else {
            loadFragment(new TourneesFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nav_host_fragment, fragment)
                .commit();
    }
}
