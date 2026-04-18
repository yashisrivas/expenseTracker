package com.expensetracker.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.User;
import com.expensetracker.ui.auth.LoginActivity;
import com.expensetracker.utils.CsvExporter;
import com.expensetracker.utils.ThemeHelper;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {
    
    private AppDatabase db;
    private SessionManager session;
    private User currentUser;
    
    private EditText etBudget;
    private Button btnSaveBudget, btnExport, btnLogout;
    private SwitchMaterial switchTheme;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        db = AppDatabase.getDatabase(this);
        session = new SessionManager(this);
        
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        
        etBudget = findViewById(R.id.etBudget);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);
        btnExport = findViewById(R.id.btnExport);
        btnLogout = findViewById(R.id.btnLogout);
        switchTheme = findViewById(R.id.switchTheme);
        
        loadUser();
        
        switchTheme.setChecked(session.isDarkMode());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkMode(isChecked);
            ThemeHelper.applyTheme(this);
        });
        
        btnSaveBudget.setOnClickListener(v -> {
            try {
                double budget = Double.parseDouble(etBudget.getText().toString());
                currentUser.monthlyBudget = budget;
                db.userDao().update(currentUser);
                Toast.makeText(this, "Budget saved!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {}
        });
        
        btnExport.setOnClickListener(v -> {
            CsvExporter.export(this, db.expenseDao().getAllForUser(currentUser.id));
        });
        
        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
    
    private void loadUser() {
        currentUser = db.userDao().getUser(session.getUserId());
        if (currentUser != null && currentUser.monthlyBudget > 0) {
            etBudget.setText(String.valueOf(currentUser.monthlyBudget));
        }
    }
}
