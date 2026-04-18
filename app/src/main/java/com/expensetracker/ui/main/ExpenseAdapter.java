package com.expensetracker.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.view.animation.AlphaAnimation;
import android.view.animation.TranslateAnimation;
import android.view.animation.Animation;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.R;
import com.expensetracker.model.Expense;
import com.expensetracker.utils.DateUtils;
import com.expensetracker.utils.InsightsEngine;

import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> list = new ArrayList<>();
    private OnItemClickListener listener;
    private int lastPosition = -1;

    public interface OnItemClickListener {
        void onEdit(Expense e);
    }

    public ExpenseAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setExpenses(List<Expense> expenses) {
        this.list = expenses;
        lastPosition = -1;
        notifyDataSetChanged();
    }

    public Expense getExpenseAt(int position) {
        return list.get(position);
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense e = list.get(position);

        // Category + emoji
        holder.tvCategory.setText(e.category);
        holder.tvIcon.setText(InsightsEngine.getCategoryEmoji(e.category));

        // Amount with color coding
        holder.tvAmount.setText(String.format("- ₹%.2f", e.amount));
        if (e.amount > 2000) {
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.error));
        } else if (e.amount > 500) {
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning));
        } else {
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.success));
        }

        // Note with fallback
        holder.tvNote.setText((e.note != null && !e.note.isEmpty()) ? e.note : e.category + " expense");

        // Smart date
        long diff = System.currentTimeMillis() - e.timestamp;
        if (diff < 86400000L) {
            holder.tvDate.setText("Today");
        } else if (diff < 172800000L) {
            holder.tvDate.setText("Yesterday");
        } else {
            holder.tvDate.setText(DateUtils.formatShortDate(e.timestamp));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(e);
        });

        // Slide-up animation
        if (position > lastPosition) {
            TranslateAnimation slideUp = new TranslateAnimation(
                    Animation.RELATIVE_TO_SELF, 0f,
                    Animation.RELATIVE_TO_SELF, 0f,
                    Animation.RELATIVE_TO_SELF, 0.2f,
                    Animation.RELATIVE_TO_SELF, 0f);
            slideUp.setDuration(300);
            AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
            fadeIn.setDuration(300);
            holder.itemView.startAnimation(slideUp);
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount, tvNote, tvIcon, tvDate;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvIcon = itemView.findViewById(R.id.tvIcon);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
