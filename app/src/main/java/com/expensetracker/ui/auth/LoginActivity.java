package com.expensetracker.ui.auth;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.User;
import com.expensetracker.ui.main.MainActivity;
import com.expensetracker.utils.AnimUtils;
import com.expensetracker.utils.ThemeHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);

        // ★ CRITICAL: Validate session against actual DB before auto-redirect
        if (session.isLoggedIn()) {
            User existingUser = db.userDao().getUser(session.getUserId());
            if (existingUser != null) {
                // Session is valid, go to dashboard
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return;
            } else {
                // Session is stale (DB was wiped), clear it
                session.logout();
            }
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Apply gradient to button programmatically (MaterialButton ignores android:background)
        applyGradientButton(btnLogin);

        btnLogin.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            v.postDelayed(this::login, 150);
        });

        findViewById(R.id.tvSignup).setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        // Entrance animations
        AnimUtils.scaleIn(findViewById(R.id.tvBrand), 100);
        AnimUtils.staggeredEntrance(200,
                findViewById(R.id.tvWelcome),
                findViewById(R.id.tvSubtitle),
                findViewById(R.id.tilEmail),
                findViewById(R.id.tilPassword),
                btnLogin,
                findViewById(R.id.llSignupLink)
        );
        findViewById(R.id.tvBrand).postDelayed(() ->
                AnimUtils.breathe(findViewById(R.id.tvBrand)), 1500);
    }

    private void applyGradientButton(MaterialButton btn) {
        try {
            btn.setBackgroundTintList(null);
            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFF6366F1, 0xFF8B5CF6}
            );
            gd.setCornerRadius(14 * getResources().getDisplayMetrics().density);
            btn.setBackground(gd);
        } catch (Exception e) {
            // Fallback: button already has app:backgroundTint in XML
        }
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            User u = db.userDao().login(email, pass);
            if (u != null) {
                session.createSession(u.id);
                Toast.makeText(this, "Welcome back, " + u.name + "! 👋", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                AnimUtils.pulse(btnLogin);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Login error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
