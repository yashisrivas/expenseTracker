package com.expensetracker.utils;

import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.model.Expense;

import java.util.ArrayList;
import java.util.List;

/**
 * Smart Insights Engine - Generates data-driven insights from spending patterns.
 */
public class InsightsEngine {

    public static class Insight {
        public String title;
        public String detail;

        public Insight(String title, String detail) {
            this.title = title;
            this.detail = detail;
        }
    }

    /**
     * Returns the emoji icon for a spending category
     */
    public static String getCategoryEmoji(String category) {
        if (category == null) return "💰";
        switch (category) {
            case "Food": return "🍔";
            case "Travel": return "✈️";
            case "Shopping": return "🛍️";
            case "Bills": return "💡";
            case "Health": return "❤️";
            case "Entertainment": return "🎬";
            case "Education": return "📚";
            case "Rent": return "🏠";
            case "Fuel": return "⛽";
            default: return "💰";
        }
    }

    /**
     * Generate top category insight
     */
    public static Insight getTopCategoryInsight(List<ExpenseDao.CategoryStat> stats) {
        if (stats == null || stats.isEmpty()) {
            return new Insight("No data yet", "Start adding expenses to see insights");
        }

        ExpenseDao.CategoryStat top = stats.get(0);
        double total = 0;
        for (ExpenseDao.CategoryStat s : stats) {
            total += s.total;
        }
        double percent = total > 0 ? (top.total / total) * 100 : 0;

        return new Insight(
            top.category + " " + getCategoryEmoji(top.category),
            String.format("%.0f%% of total (₹%.0f)", percent, top.total)
        );
    }

    /**
     * Generate spending trend insight (this week vs last week)
     */
    public static Insight getSpendingTrendInsight(double thisWeekTotal, double lastWeekTotal) {
        if (lastWeekTotal <= 0 && thisWeekTotal <= 0) {
            return new Insight("No trend data", "Keep tracking to see trends");
        }

        if (lastWeekTotal <= 0) {
            return new Insight("New tracker!", "₹" + String.format("%.0f", thisWeekTotal) + " spent this week");
        }

        double diff = thisWeekTotal - lastWeekTotal;
        double percent = (Math.abs(diff) / lastWeekTotal) * 100;

        if (diff > 0) {
            return new Insight(
                "↗ +" + String.format("%.1f", percent) + "%",
                "Spending increased vs last week"
            );
        } else {
            return new Insight(
                "↘ -" + String.format("%.1f", percent) + "%",
                "Great! Spending decreased"
            );
        }
    }

    /**
     * Generate smart suggestion
     */
    public static Insight getSuggestion(List<ExpenseDao.CategoryStat> stats, double budget, double monthlySpend) {
        if (stats == null || stats.isEmpty()) {
            return new Insight("Add expenses", "Start tracking to get personalized tips");
        }

        // Budget warning
        if (budget > 0 && monthlySpend > budget * 0.9) {
            double over = monthlySpend - budget;
            if (over > 0) {
                return new Insight(
                    "Over budget!",
                    "Cut " + stats.get(0).category + " by ₹" + String.format("%.0f", over)
                );
            } else {
                return new Insight(
                    "Almost at limit",
                    "Only ₹" + String.format("%.0f", budget - monthlySpend) + " remaining"
                );
            }
        }

        // Category diversity
        if (stats.size() == 1) {
            return new Insight(
                "Diversify tracking",
                "All spending in " + stats.get(0).category
            );
        }

        // Top category reduction
        ExpenseDao.CategoryStat top = stats.get(0);
        double total = 0;
        for (ExpenseDao.CategoryStat s : stats) total += s.total;
        double percent = (top.total / total) * 100;

        if (percent > 50) {
            return new Insight(
                "Reduce " + top.category,
                String.format("%.0f%% of spending — try cutting 20%%", percent)
            );
        }

        return new Insight(
            "Looking good! 👏",
            "Your spending is well distributed"
        );
    }
}
