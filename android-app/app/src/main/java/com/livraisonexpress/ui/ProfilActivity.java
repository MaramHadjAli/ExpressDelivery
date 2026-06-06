package com.livraisonexpress.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.livraisonexpress.R;
import com.livraisonexpress.manager.SessionManager;

public class ProfilActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    private TextView tv_user_name, tv_user_role, tv_support;
    private RadioGroup rg_theme;
    private RadioButton rb_theme_light, rb_theme_dark, rb_theme_system;
    private TextInputEditText et_old_pwd, et_new_pwd, et_confirm_pwd;
    private Button btn_update_pwd, btn_logout;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        sessionManager = SessionManager.getInstance(this);
        prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);

        initViews();
        loadTheme();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tv_user_name = findViewById(R.id.tv_user_name);
        tv_user_role = findViewById(R.id.tv_user_role);
        tv_support = findViewById(R.id.tv_support);

        rg_theme = findViewById(R.id.rg_theme);
        rb_theme_light = findViewById(R.id.rb_theme_light);
        rb_theme_dark = findViewById(R.id.rb_theme_dark);
        rb_theme_system = findViewById(R.id.rb_theme_system);

        et_old_pwd = findViewById(R.id.et_old_pwd);
        et_new_pwd = findViewById(R.id.et_new_pwd);
        et_confirm_pwd = findViewById(R.id.et_confirm_pwd);

        btn_update_pwd = findViewById(R.id.btn_update_pwd);
        btn_logout = findViewById(R.id.btn_logout);

        String role = sessionManager.getUserRole() != null ? sessionManager.getUserRole() : "Utilisateur";
        tv_user_name.setText("Utilisateur " + sessionManager.getUserId());
        tv_user_role.setText(role);

        rg_theme.setOnCheckedChangeListener((group, checkedId) -> {
            int mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (checkedId == R.id.rb_theme_light) {
                mode = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.rb_theme_dark) {
                mode = AppCompatDelegate.MODE_NIGHT_YES;
            }
            prefs.edit().putInt("theme_mode", mode).apply();
            AppCompatDelegate.setDefaultNightMode(mode);
        });

        btn_update_pwd.setOnClickListener(v -> changePassword());

        tv_support.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@livraisonexpress.com"));
            startActivity(Intent.createChooser(intent, "Envoyer un e-mail"));
        });

        btn_logout.setOnClickListener(v -> confirmLogout());
    }

    private void loadTheme() {
        int savedMode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (savedMode == AppCompatDelegate.MODE_NIGHT_NO) {
            rb_theme_light.setChecked(true);
        } else if (savedMode == AppCompatDelegate.MODE_NIGHT_YES) {
            rb_theme_dark.setChecked(true);
        } else {
            rb_theme_system.setChecked(true);
        }
    }

    private void changePassword() {
        String oldPwd = et_old_pwd.getText() != null ? et_old_pwd.getText().toString() : "";
        String newPwd = et_new_pwd.getText() != null ? et_new_pwd.getText().toString() : "";
        String confirmPwd = et_confirm_pwd.getText() != null ? et_confirm_pwd.getText().toString() : "";

        if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPwd.length() < 6) {
            Toast.makeText(this, "Le nouveau mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPwd.equals(confirmPwd)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Mot de passe modifié", Toast.LENGTH_SHORT).show();
        et_old_pwd.setText("");
        et_new_pwd.setText("");
        et_confirm_pwd.setText("");
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finishAffinity();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
