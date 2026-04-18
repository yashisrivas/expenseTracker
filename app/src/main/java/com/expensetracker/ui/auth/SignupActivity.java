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

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword;
    private MaterialButton btnSignup;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignup = findViewById(R.id.btnSignup);

        // Apply gradient button
        applyGradientButton(btnSignup);

        btnSignup.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            v.postDelayed(this::signup, 150);
        });

        findViewById(R.id.tvLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        // Entrance animations
        AnimUtils.scaleIn(findViewById(R.id.tvBrand), 100);
        AnimUtils.staggeredEntrance(200,
                findViewById(R.id.tvCreate),
                findViewById(R.id.tvSubtitle),
                findViewById(R.id.tilName),
                findViewById(R.id.tilEmail),
                findViewById(R.id.tilPassword),
                btnSignup,
                findViewById(R.id.llLoginLink)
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

    private void signup() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pass.length() < 4) {
            Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            User existing = db.userDao().getByEmail(email);
            if (existing != null) {
                Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show();
                AnimUtils.pulse(btnSignup);
                return;
            }

            User u = new User();
            u.name = name;
            u.email = email;
            u.password = pass;
            u.monthlyBudget = 0;

            long id = db.userDao().insert(u);
            if (id > 0) {
                session.createSession((int) id);
                Toast.makeText(this, "Welcome, " + name + "! 🚀", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                Toast.makeText(this, "Signup failed, try again", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
