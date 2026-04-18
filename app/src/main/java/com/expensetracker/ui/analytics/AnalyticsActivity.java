package com.expensetracker.ui.analytics;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.ui.auth.LoginActivity;
import com.expensetracker.ui.main.MainActivity;
import com.expensetracker.ui.profile.ProfileActivity;
import com.expensetracker.utils.AnimUtils;
import com.expensetracker.utils.DateUtils;
import com.expensetracker.utils.InsightsEngine;
import com.expensetracker.utils.ThemeHelper;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private AppDatabase db;
    private SessionManager session;
    private int userId;
    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;
    private RadioGroup rgTimeFilter;
    private BottomNavigationView bottomNav;

    private TextView tvInsightTopCat, tvInsightTopCatDetail;
    private TextView tvInsightTrend, tvInsightTrendDetail;
    private TextView tvInsightSuggestion, tvInsightSuggestionDetail;

    private int currentFilter = R.id.rbMonth;
    private boolean isFirstLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        db = AppDatabase.getDatabase(this);

        // ★ CRITICAL: Validate user
        if (!session.isLoggedIn()) { redirectToLogin(); return; }
        User user = db.userDao().getUser(session.getUserId());
        if (user == null) { session.logout(); redirectToLogin(); return; }
        userId = user.id;

        setContentView(R.layout.activity_analytics);

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        rgTimeFilter = findViewById(R.id.rgTimeFilter);
        bottomNav = findViewById(R.id.bottomNav);

        tvInsightTopCat = findViewById(R.id.tvInsightTopCat);
        tvInsightTopCatDetail = findViewById(R.id.tvInsightTopCatDetail);
        tvInsightTrend = findViewById(R.id.tvInsightTrend);
        tvInsightTrendDetail = findViewById(R.id.tvInsightTrendDetail);
        tvInsightSuggestion = findViewById(R.id.tvInsightSuggestion);
        tvInsightSuggestionDetail = findViewById(R.id.tvInsightSuggestionDetail);

        setupBottomNav();

        rgTimeFilter.setOnCheckedChangeListener((group, checkedId) -> {
            currentFilter = checkedId;
            loadAllCharts();
            generateInsights();
        });

        loadAllCharts();
        generateInsights();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.post(() -> bottomNav.setSelectedItemId(R.id.nav_analytics));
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
        try {
            // Insight cards
            animateCardParent(tvInsightTopCat, 200);
            animateCardParent(tvInsightTrend, 350);
            animateCardParent(tvInsightSuggestion, 500);
            // Chart cards
            animateCardParent(lineChart, 400);
            animateCardParent(barChart, 550);
            animateCardParent(pieChart, 700);
        } catch (Exception ignored) {}
    }

    private void animateCardParent(View child, int delay) {
        try {
            View v = child;
            while (v != null && !(v instanceof MaterialCardView)) {
                v = (v.getParent() instanceof View) ? (View) v.getParent() : null;
            }
            if (v != null) AnimUtils.fadeSlideUp(v, delay);
            else AnimUtils.fadeSlideUp(child, delay);
        } catch (Exception ignored) {}
    }

    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_analytics);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_analytics) {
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

    private void loadAllCharts() {
        setupPieChart();
        setupBarChart();
        setupLineChart();
    }

    private long getFilterStartTime() {
        if (currentFilter == R.id.rbMonth) return DateUtils.getStartOfMonth();
        else if (currentFilter == R.id.rbWeek) return DateUtils.getStartOfWeek();
        else if (currentFilter == R.id.rbDay) return DateUtils.getStartOfDay();
        return DateUtils.getStartOfMonth();
    }

    private int[] getChartColors() {
        return new int[]{
                ContextCompat.getColor(this, R.color.chart1),
                ContextCompat.getColor(this, R.color.chart2),
                ContextCompat.getColor(this, R.color.chart3),
                ContextCompat.getColor(this, R.color.chart4),
                ContextCompat.getColor(this, R.color.chart5),
                ContextCompat.getColor(this, R.color.chart6),
                ContextCompat.getColor(this, R.color.chart7)
        };
    }

    private void setupPieChart() {
        try {
            List<ExpenseDao.CategoryStat> stats = db.expenseDao().getStatsFromTimestamp(userId, getFilterStartTime());
            if (stats == null || stats.isEmpty()) { pieChart.setData(null); pieChart.invalidate(); return; }

            ArrayList<PieEntry> entries = new ArrayList<>();
            int[] cc = getChartColors();
            int[] colors = new int[stats.size()];
            for (int i = 0; i < stats.size(); i++) {
                entries.add(new PieEntry((float) stats.get(i).total, stats.get(i).category));
                colors[i] = cc[i % cc.length];
            }

            PieDataSet ds = new PieDataSet(entries, "");
            ds.setColors(colors);
            ds.setDrawValues(true);
            ds.setValueTextSize(11f);
            ds.setValueTextColor(Color.WHITE);
            ds.setSliceSpace(3f);

            pieChart.setData(new PieData(ds));
            pieChart.setUsePercentValues(true);
            pieChart.getDescription().setEnabled(false);
            pieChart.setDrawHoleEnabled(true);
            pieChart.setHoleColor(Color.TRANSPARENT);
            pieChart.setTransparentCircleAlpha(0);
            pieChart.setHoleRadius(50f);
            pieChart.getLegend().setEnabled(true);
            pieChart.getLegend().setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
            pieChart.setEntryLabelColor(Color.TRANSPARENT);
            pieChart.setTouchEnabled(false);
            pieChart.setRotationEnabled(false);
            pieChart.setDragDecelerationEnabled(false);
            pieChart.animateY(1400);
            pieChart.invalidate();
        } catch (Exception ignored) {}
    }

    private void setupBarChart() {
        try {
            List<Expense> expenses = db.expenseDao().getFromTimestamp(userId, getFilterStartTime());

            LinkedHashMap<String, Float> daily = new LinkedHashMap<>();
            for (Expense e : expenses) {
                String day = DateUtils.getDayLabel(e.timestamp);
                daily.put(day, daily.getOrDefault(day, 0f) + (float) e.amount);
            }

            ArrayList<BarEntry> entries = new ArrayList<>();
            ArrayList<String> labels = new ArrayList<>();
            int ix = 0;
            for (Map.Entry<String, Float> entry : daily.entrySet()) {
                entries.add(new BarEntry(ix++, entry.getValue()));
                labels.add(entry.getKey());
            }
            if (entries.isEmpty()) { entries.add(new BarEntry(0, 0)); labels.add("—"); }

            BarDataSet ds = new BarDataSet(entries, "");
            ds.setColor(ContextCompat.getColor(this, R.color.chart5));
            ds.setDrawValues(false);

            BarData data = new BarData(ds);
            data.setBarWidth(0.6f);

            int tc = ContextCompat.getColor(this, R.color.textSecondary);
            barChart.setData(data);
            barChart.getDescription().setEnabled(false);
            barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
            barChart.getXAxis().setDrawGridLines(false);
            barChart.getXAxis().setTextColor(tc);
            barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
            barChart.getXAxis().setGranularity(1f);
            barChart.getAxisLeft().setTextColor(tc);
            barChart.getAxisLeft().setDrawGridLines(false);
            barChart.getAxisRight().setEnabled(false);
            barChart.getLegend().setEnabled(false);
            barChart.setDrawGridBackground(false);
            barChart.setTouchEnabled(true);
            barChart.setDragEnabled(false);
            barChart.setScaleEnabled(false);
            barChart.setPinchZoom(false);
            barChart.setDoubleTapToZoomEnabled(false);
            barChart.animateY(1000);
            barChart.invalidate();
        } catch (Exception ignored) {}
    }

    private void setupLineChart() {
        try {
            List<Expense> expenses = db.expenseDao().getFromTimestamp(userId, getFilterStartTime());
            Collections.reverse(expenses);

            ArrayList<Entry> entries = new ArrayList<>();
            float walk = 0;
            for (int i = 0; i < expenses.size(); i++) {
                walk += expenses.get(i).amount;
                entries.add(new Entry(i, walk));
            }
            if (entries.isEmpty()) entries.add(new Entry(0, 0));

            int lineColor = ContextCompat.getColor(this, R.color.accentCyan);
            int fillColor = ContextCompat.getColor(this, R.color.chart5);
            int tc = ContextCompat.getColor(this, R.color.textSecondary);

            LineDataSet ds = new LineDataSet(entries, "");
            ds.setColor(lineColor);
            ds.setLineWidth(2.5f);
            ds.setDrawCircles(false);
            ds.setDrawFilled(true);
            ds.setFillColor(fillColor);
            ds.setFillAlpha(50);
            ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            ds.setDrawValues(false);

            lineChart.setData(new LineData(ds));
            lineChart.getDescription().setEnabled(false);
            lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
            lineChart.getXAxis().setDrawGridLines(false);
            lineChart.getXAxis().setTextColor(tc);
            lineChart.getAxisLeft().setTextColor(tc);
            lineChart.getAxisLeft().setDrawGridLines(false);
            lineChart.getAxisRight().setEnabled(false);
            lineChart.getLegend().setEnabled(false);
            lineChart.setDrawGridBackground(false);
            lineChart.setTouchEnabled(true);
            lineChart.setDragEnabled(false);
            lineChart.setScaleEnabled(false);
            lineChart.setPinchZoom(false);
            lineChart.setDoubleTapToZoomEnabled(false);
            lineChart.animateX(1500);
            lineChart.invalidate();
        } catch (Exception ignored) {}
    }

    private void generateInsights() {
        try {
            List<ExpenseDao.CategoryStat> stats = db.expenseDao().getStatsFromTimestamp(userId, DateUtils.getStartOfMonth());
            InsightsEngine.Insight topCat = InsightsEngine.getTopCategoryInsight(stats);
            tvInsightTopCat.setText(topCat.title);
            tvInsightTopCatDetail.setText(topCat.detail);

            double thisWeek = db.expenseDao().getSumFromTimestamp(userId, DateUtils.getStartOfWeek());
            List<Expense> lastWeekEx = db.expenseDao().getFromTimestampRange(userId, DateUtils.getStartOfLastWeek(), DateUtils.getStartOfWeek());
            double lastWeek = 0;
            for (Expense e : lastWeekEx) lastWeek += e.amount;

            InsightsEngine.Insight trend = InsightsEngine.getSpendingTrendInsight(thisWeek, lastWeek);
            tvInsightTrend.setText(trend.title);
            tvInsightTrendDetail.setText(trend.detail);

            double monthlySpend = db.expenseDao().getSumFromTimestamp(userId, DateUtils.getStartOfMonth());
            User user = db.userDao().getUser(userId);
            double budget = (user != null) ? user.monthlyBudget : 0;

            InsightsEngine.Insight suggestion = InsightsEngine.getSuggestion(stats, budget, monthlySpend);
            tvInsightSuggestion.setText(suggestion.title);
            tvInsightSuggestionDetail.setText(suggestion.detail);
        } catch (Exception e) {
            tvInsightTopCat.setText("No data");
            tvInsightTopCatDetail.setText("Add expenses to see insights");
        }
    }
}
