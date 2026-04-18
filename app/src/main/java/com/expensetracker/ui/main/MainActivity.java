package com.expensetracker.ui.main;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.ui.analytics.AnalyticsActivity;
import com.expensetracker.ui.auth.LoginActivity;
import com.expensetracker.ui.profile.ProfileActivity;
import com.expensetracker.utils.AnimUtils;
import com.expensetracker.utils.DateUtils;
import com.expensetracker.utils.ThemeHelper;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager session;
    private User currentUser;

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private TextView tvBudgetSpent, tvBudgetWarning, tvEmpty, tvGreeting, tvSubGreeting;
    private TextView tvTotalBalance, tvBalanceTrend;
    private TextView tvTodaySpend, tvWeekSpend, tvMonthSpend;
    private ProgressBar pbBudget;
    private RadioGroup rgTimeFilter;
    private EditText etSearch;
    private Spinner spinnerFilter;
    private PieChart pieChart;
    private BottomNavigationView bottomNav;
    private View fab;

    private List<Expense> allCurrentExpenses = new ArrayList<>();

    private int currentFilter = R.id.rbMonth;
    private String categoryFilter = "All";
    private boolean isFirstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);

        // ★ CRITICAL: Validate user exists in DB
        if (!session.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        currentUser = db.userDao().getUser(session.getUserId());
        if (currentUser == null) {
            // Session is stale, user was deleted from DB
            session.logout();
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupBottomNav();

        fab.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            v.postDelayed(() -> showBottomSheet(null), 100);
        });

        rgTimeFilter.setOnCheckedChangeListener((group, checkedId) -> {
            currentFilter = checkedId;
            loadData();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterList(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        String[] cats = {"All", "Food", "Travel", "Shopping", "Bills", "Health", "Entertainment", "Education", "Rent", "Fuel", "Other"};
        spinnerFilter.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cats));
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoryFilter = cats[position];
                filterList();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Set greeting immediately
        tvGreeting.setText(DateUtils.getGreeting() + ", " + currentUser.name + " 👋");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUser == null) return;

        // Refresh user data (budget may have changed)
        currentUser = db.userDao().getUser(session.getUserId());
        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        loadData();

        bottomNav.post(() -> bottomNav.setSelectedItemId(R.id.nav_dashboard));

        if (isFirstLoad) {
            playEntranceAnimation();
            isFirstLoad = false;
        }
    }

    private void redirectToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void playEntranceAnimation() {
        AnimUtils.fadeSlideUp(tvGreeting, 0);
        AnimUtils.fadeSlideUp(tvSubGreeting, 80);

        // Balance card
        View balanceCard = findViewById(R.id.tvTotalBalance);
        if (balanceCard != null) {
            View parent = (View) balanceCard.getParent();
            if (parent != null) {
                View grandparent = (View) parent.getParent();
                if (grandparent != null) AnimUtils.fadeSlideUp(grandparent, 200);
            }
        }

        // Quick stats — find parent MaterialCardView
        animateParentCard(tvTodaySpend, 350);
        animateParentCard(tvWeekSpend, 430);
        animateParentCard(tvMonthSpend, 510);

        // Budget card
        animateParentCard(tvBudgetSpent, 600);

        // Pie chart
        View pieParent = findViewById(R.id.cardPieChart);
        if (pieParent != null) AnimUtils.fadeSlideUp(pieParent, 700);

        // FAB bounces in
        AnimUtils.scaleIn(fab, 900);

        // Animate numbers after a short delay
        new Handler(Looper.getMainLooper()).postDelayed(this::animateNumbers, 500);
    }

    private void animateParentCard(View child, int delay) {
        try {
            View parent = (View) child.getParent();
            while (parent != null && !(parent instanceof com.google.android.material.card.MaterialCardView)) {
                parent = (View) parent.getParent();
            }
            if (parent != null) AnimUtils.fadeSlideUp(parent, delay);
        } catch (Exception ignored) {}
    }

    private void animateNumbers() {
        if (currentUser == null) return;
        int uid = currentUser.id;
        try {
            double todaySum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfDay());
            double weekSum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfWeek());
            double monthSum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfMonth());
            AnimUtils.counterAnimation(tvTodaySpend, todaySum, "₹");
            AnimUtils.counterAnimation(tvWeekSpend, weekSum, "₹");
            AnimUtils.counterAnimation(tvMonthSpend, monthSum, "₹");
            AnimUtils.counterAnimationFull(tvTotalBalance, monthSum, "₹");
        } catch (Exception ignored) {}
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        tvBudgetWarning = findViewById(R.id.tvBudgetWarning);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvSubGreeting = findViewById(R.id.tvSubGreeting);
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvBalanceTrend = findViewById(R.id.tvBalanceTrend);
        tvTodaySpend = findViewById(R.id.tvTodaySpend);
        tvWeekSpend = findViewById(R.id.tvWeekSpend);
        tvMonthSpend = findViewById(R.id.tvMonthSpend);
        pbBudget = findViewById(R.id.pbBudget);
        rgTimeFilter = findViewById(R.id.rgTimeFilter);
        etSearch = findViewById(R.id.etSearch);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        pieChart = findViewById(R.id.pieChart);
        bottomNav = findViewById(R.id.bottomNav);
        fab = findViewById(R.id.fab);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                return true;
            } else if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(this::showBottomSheet);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder v, @NonNull RecyclerView.ViewHolder t) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder v, int dir) {
                int pos = v.getAdapterPosition();
                Expense e = adapter.getExpenseAt(pos);
                if (dir == ItemTouchHelper.LEFT) {
                    try {
                        db.expenseDao().delete(e);
                        Toast.makeText(MainActivity.this, "Expense deleted ✅", Toast.LENGTH_SHORT).show();
                        loadData();
                    } catch (Exception ex) {
                        adapter.notifyItemChanged(pos);
                    }
                } else if (dir == ItemTouchHelper.RIGHT) {
                    adapter.notifyItemChanged(pos);
                    showBottomSheet(e);
                }
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void loadData() {
        if (currentUser == null) return;
        int uid = currentUser.id;

        try {
            long startTime = 0;
            if (currentFilter == R.id.rbMonth) startTime = DateUtils.getStartOfMonth();
            else if (currentFilter == R.id.rbWeek) startTime = DateUtils.getStartOfWeek();
            else if (currentFilter == R.id.rbDay) startTime = DateUtils.getStartOfDay();

            if (startTime > 0) {
                allCurrentExpenses = db.expenseDao().getFromTimestamp(uid, startTime);
            } else {
                allCurrentExpenses = db.expenseDao().getAllForUser(uid);
            }
        } catch (Exception e) {
            allCurrentExpenses = new ArrayList<>();
        }

        filterList();
        updateQuickStats();
        updateBudgetUI();
        updatePieChart();
        updateSubGreeting();
    }

    private void filterList() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        List<Expense> filtered = new ArrayList<>();

        for (Expense e : allCurrentExpenses) {
            boolean matchesCat = categoryFilter.equals("All") || e.category.equals(categoryFilter);
            boolean matchesQuery = query.isEmpty() ||
                    (e.note != null && e.note.toLowerCase().contains(query)) ||
                    e.category.toLowerCase().contains(query);
            if (matchesCat && matchesQuery) filtered.add(e);
        }

        adapter.setExpenses(filtered);

        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void updateSubGreeting() {
        int count = allCurrentExpenses.size();
        if (count == 0) {
            tvSubGreeting.setText("Tap + to add your first expense!");
        } else {
            double total = 0;
            for (Expense e : allCurrentExpenses) total += e.amount;
            double avg = total / Math.max(count, 1);
            tvSubGreeting.setText(count + " transactions • Avg ₹" + String.format("%.0f", avg));
        }
    }

    private void updateQuickStats() {
        if (currentUser == null) return;
        int uid = currentUser.id;

        try {
            double todaySum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfDay());
            double weekSum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfWeek());
            double monthSum = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfMonth());

            tvTodaySpend.setText(formatCurrency(todaySum));
            tvWeekSpend.setText(formatCurrency(weekSum));
            tvMonthSpend.setText(formatCurrency(monthSum));
            tvTotalBalance.setText(String.format("₹%.2f", monthSum));

            // Trend vs last month
            double allFromLastMonth = db.expenseDao().getSumFromTimestamp(uid, DateUtils.getStartOfLastMonth());
            double lastMonthOnly = allFromLastMonth - monthSum;
            if (lastMonthOnly > 0) {
                double diff = monthSum - lastMonthOnly;
                double pct = (Math.abs(diff) / lastMonthOnly) * 100;
                tvBalanceTrend.setText(diff > 0
                        ? String.format("↗ %.0f%% more than last month", pct)
                        : String.format("↘ %.0f%% less than last month", pct));
            } else {
                tvBalanceTrend.setText("This month's spending");
            }
        } catch (Exception e) {
            tvTodaySpend.setText("₹0");
            tvWeekSpend.setText("₹0");
            tvMonthSpend.setText("₹0");
            tvTotalBalance.setText("₹0.00");
            tvBalanceTrend.setText("Start adding expenses");
        }
    }

    private void updateBudgetUI() {
        if (currentUser == null) return;

        try {
            double spent = db.expenseDao().getSumFromTimestamp(currentUser.id, DateUtils.getStartOfMonth());
            double budget = currentUser.monthlyBudget;

            tvBudgetSpent.setText(String.format("₹%.0f / ₹%.0f", spent, budget));

            if (budget > 0) {
                int progress = (int) ((spent / budget) * 100);
                pbBudget.setProgress(Math.min(progress, 100));

                if (spent > budget) {
                    tvBudgetWarning.setText("⚠ Over budget by ₹" + String.format("%.0f", spent - budget));
                    tvBudgetWarning.setTextColor(ContextCompat.getColor(this, R.color.error));
                } else {
                    tvBudgetWarning.setText(String.format("✅ ₹%.0f remaining", budget - spent));
                    tvBudgetWarning.setTextColor(ContextCompat.getColor(this, R.color.success));
                }
            } else {
                pbBudget.setProgress(0);
                tvBudgetWarning.setText("Set your budget in Profile →");
                tvBudgetWarning.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            }
        } catch (Exception e) {
            pbBudget.setProgress(0);
        }
    }

    private void updatePieChart() {
        if (currentUser == null) return;

        try {
            long startTime = DateUtils.getStartOfMonth();
            if (currentFilter == R.id.rbWeek) startTime = DateUtils.getStartOfWeek();
            else if (currentFilter == R.id.rbDay) startTime = DateUtils.getStartOfDay();

            List<ExpenseDao.CategoryStat> stats = db.expenseDao().getStatsFromTimestamp(currentUser.id, startTime);

            if (stats == null || stats.isEmpty()) {
                pieChart.setData(null);
                pieChart.invalidate();
                return;
            }

            ArrayList<PieEntry> entries = new ArrayList<>();
            int[] chartColors = {
                    ContextCompat.getColor(this, R.color.chart1),
                    ContextCompat.getColor(this, R.color.chart2),
                    ContextCompat.getColor(this, R.color.chart3),
                    ContextCompat.getColor(this, R.color.chart4),
                    ContextCompat.getColor(this, R.color.chart5),
                    ContextCompat.getColor(this, R.color.chart6),
                    ContextCompat.getColor(this, R.color.chart7)
            };
            int[] colors = new int[stats.size()];

            for (int i = 0; i < stats.size(); i++) {
                entries.add(new PieEntry((float) stats.get(i).total, stats.get(i).category));
                colors[i] = chartColors[i % chartColors.length];
            }

            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setColors(colors);
            dataSet.setDrawValues(false);
            dataSet.setSliceSpace(3f);

            pieChart.setData(new PieData(dataSet));
            pieChart.getDescription().setEnabled(false);
            pieChart.setDrawHoleEnabled(true);
            pieChart.setHoleColor(Color.TRANSPARENT);
            pieChart.setTransparentCircleAlpha(0);
            pieChart.setHoleRadius(55f);
            pieChart.getLegend().setEnabled(true);
            pieChart.getLegend().setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            pieChart.setEntryLabelColor(Color.TRANSPARENT);
            pieChart.animateY(1200);
            pieChart.invalidate();
        } catch (Exception ignored) {}
    }

    private String formatCurrency(double amount) {
        if (amount >= 100000) return String.format("₹%.1fL", amount / 100000);
        else if (amount >= 1000) return String.format("₹%.1fK", amount / 1000);
        else return String.format("₹%.0f", amount);
    }

    private void showBottomSheet(Expense e) {
        ExpenseBottomSheet sheet = (e != null)
                ? new ExpenseBottomSheet(e, this::onExpenseSaved)
                : new ExpenseBottomSheet(this::onExpenseSaved);
        sheet.show(getSupportFragmentManager(), "ExpenseBottomSheet");
    }

    private void onExpenseSaved() {
        // Post to main handler to ensure UI is ready
        new Handler(Looper.getMainLooper()).post(() -> {
            loadData();
            animateNumbers();
        });
    }
}
