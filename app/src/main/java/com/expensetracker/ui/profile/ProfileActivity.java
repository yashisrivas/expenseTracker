package com.expensetracker.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.ui.analytics.AnalyticsActivity;
import com.expensetracker.ui.auth.LoginActivity;
import com.expensetracker.ui.main.MainActivity;
import com.expensetracker.utils.AnimUtils;
import com.expensetracker.utils.CsvExporter;
import com.expensetracker.utils.ThemeHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import android.view.View;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager session;
    private User currentUser;

    private TextView tvProfileInitial, tvProfileName, tvProfileEmail;
    private TextInputEditText etBudget;
    private MaterialButton btnSaveBudget, btnExport, btnBackup, btnLogout;
    private SwitchMaterial switchTheme;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);

        // ★ CRITICAL: Validate user
        if (!session.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        currentUser = db.userDao().getUser(session.getUserId());
        if (currentUser == null) {
            session.logout();
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_profile);

        initViews();
        setupBottomNav();
        loadUserUI();
        setupListeners();
        playEntranceAnimation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.post(() -> bottomNav.setSelectedItemId(R.id.nav_profile));
    }

    private void redirectToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void playEntranceAnimation() {
        View avatar = tvProfileInitial.getParent() instanceof View ? (View) tvProfileInitial.getParent() : null;
        if (avatar != null) AnimUtils.scaleIn(avatar, 100);
        AnimUtils.fadeSlideUp(tvProfileName, 200);
        AnimUtils.fadeSlideUp(tvProfileEmail, 280);
    }

    private void initViews() {
        tvProfileInitial = findViewById(R.id.tvProfileInitial);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        etBudget = findViewById(R.id.etBudget);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);
        btnExport = findViewById(R.id.btnExport);
        btnBackup = findViewById(R.id.btnBackup);
        btnLogout = findViewById(R.id.btnLogout);
        switchTheme = findViewById(R.id.switchTheme);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }

    private void loadUserUI() {
        String initial = (currentUser.name != null && !currentUser.name.isEmpty())
                ? String.valueOf(currentUser.name.charAt(0)).toUpperCase()
                : "?";
        tvProfileInitial.setText(initial);
        tvProfileName.setText(currentUser.name);
        tvProfileEmail.setText(currentUser.email);

        if (currentUser.monthlyBudget > 0) {
            etBudget.setText(String.valueOf(currentUser.monthlyBudget));
        }
    }

    private void setupListeners() {
        // Dark mode toggle
        switchTheme.setChecked(session.isDarkMode());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkMode(isChecked);
            ThemeHelper.applyTheme(this);
        });

        // Save budget
        btnSaveBudget.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);

            // Refresh user from DB
            currentUser = db.userDao().getUser(session.getUserId());
            if (currentUser == null) {
                Toast.makeText(this, "Session expired, please re-login", Toast.LENGTH_SHORT).show();
                redirectToLogin();
                return;
            }

            try {
                String budgetStr = etBudget.getText().toString().trim();
                if (budgetStr.isEmpty()) {
                    Toast.makeText(this, "Enter a budget amount", Toast.LENGTH_SHORT).show();
                    return;
                }
                double budget = Double.parseDouble(budgetStr);
                if (budget <= 0) {
                    Toast.makeText(this, "Budget must be positive", Toast.LENGTH_SHORT).show();
                    return;
                }
                currentUser.monthlyBudget = budget;
                db.userDao().update(currentUser);
                Toast.makeText(this, "Budget saved! ✅", Toast.LENGTH_SHORT).show();
                AnimUtils.pulse(v);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Export CSV
        btnExport.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);

            // Re-fetch user to ensure valid
            currentUser = db.userDao().getUser(session.getUserId());
            if (currentUser == null) {
                Toast.makeText(this, "Session expired, please re-login", Toast.LENGTH_SHORT).show();
                redirectToLogin();
                return;
            }

            try {
                List<Expense> allExpenses = db.expenseDao().getAllForUser(currentUser.id);
                if (allExpenses.isEmpty()) {
                    Toast.makeText(this, "No expenses to export", Toast.LENGTH_SHORT).show();
                } else {
                    CsvExporter.export(this, allExpenses);
                    Toast.makeText(this, "Exported " + allExpenses.size() + " expenses 📊", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Backup
        btnBackup.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            try {
                File dbFile = getDatabasePath("expense-db");
                File backupDir = new File(getExternalFilesDir(null), "Backups");
                if (!backupDir.exists()) backupDir.mkdirs();
                File backup = new File(backupDir, "expense-db-backup");

                FileChannel src = new FileInputStream(dbFile).getChannel();
                FileChannel dst = new FileOutputStream(backup).getChannel();
                dst.transferFrom(src, 0, src.size());
                src.close();
                dst.close();

                Toast.makeText(this, "Backup saved! 📦", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Backup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            v.postDelayed(() -> {
                session.logout();
                redirectToLogin();
            }, 200);
        });
    }
}
