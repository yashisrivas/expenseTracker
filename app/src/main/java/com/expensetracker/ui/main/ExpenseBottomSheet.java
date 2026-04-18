package com.expensetracker.ui.main;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.expensetracker.R;
import com.expensetracker.auth.SessionManager;
import com.expensetracker.database.AppDatabase;
import com.expensetracker.model.Expense;
import com.expensetracker.utils.AnimUtils;
import com.expensetracker.utils.DateUtils;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class ExpenseBottomSheet extends BottomSheetDialogFragment {

    private TextInputEditText etAmount, etNote;
    private AutoCompleteTextView actCategory;
    private MaterialButton btnSave;
    private TextView tvSheetTitle, tvDatePicker;

    private AppDatabase db;
    private SessionManager session;
    private Expense expenseToEdit = null;
    private Runnable onSaveCallback;

    private long selectedTimestamp = System.currentTimeMillis();
    private boolean dataSaved = false;

    // Constructor for NEW expense
    public ExpenseBottomSheet(Runnable callback) {
        this.onSaveCallback = callback;
    }

    // Constructor for EDITING existing expense
    public ExpenseBottomSheet(Expense e, Runnable callback) {
        this.expenseToEdit = e;
        this.onSaveCallback = callback;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        db = AppDatabase.getDatabase(requireContext());
        session = new SessionManager(requireContext());

        etAmount = view.findViewById(R.id.etAmount);
        etNote = view.findViewById(R.id.etNote);
        actCategory = view.findViewById(R.id.actCategory);
        btnSave = view.findViewById(R.id.btnSave);
        tvSheetTitle = view.findViewById(R.id.tvSheetTitle);
        tvDatePicker = view.findViewById(R.id.tvDatePicker);

        String[] categories = {"Food", "Travel", "Shopping", "Bills", "Health", "Entertainment", "Education", "Rent", "Fuel", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categories);
        actCategory.setAdapter(adapter);

        if (expenseToEdit != null) {
            tvSheetTitle.setText("Edit Expense");
            etAmount.setText(String.valueOf(expenseToEdit.amount));
            etNote.setText(expenseToEdit.note);
            actCategory.setText(expenseToEdit.category, false);
            selectedTimestamp = expenseToEdit.timestamp;
            btnSave.setText("Update Expense");
        }

        tvDatePicker.setText(DateUtils.formatTimestamp(selectedTimestamp));
        tvDatePicker.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> {
            AnimUtils.pressEffect(v);
            v.postDelayed(this::saveExpense, 100);
        });

        // Subtle entrance animation
        AnimUtils.fadeSlideUp(tvSheetTitle, 0);
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(selectedTimestamp);
        new DatePickerDialog(requireContext(), (dialogView, y, m, d) -> {
            Calendar newDate = Calendar.getInstance();
            newDate.set(y, m, d);
            selectedTimestamp = newDate.getTimeInMillis();
            tvDatePicker.setText(DateUtils.formatTimestamp(selectedTimestamp));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String cat = actCategory.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (amountStr.isEmpty() || cat.isEmpty()) {
            Toast.makeText(requireContext(), "Amount and Category are required", Toast.LENGTH_SHORT).show();
            AnimUtils.pulse(btnSave);
            return;
        }

        try {
            double amt = Double.parseDouble(amountStr);
            if (amt <= 0) {
                Toast.makeText(requireContext(), "Amount must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = session.getUserId();
            if (userId == -1) {
                Toast.makeText(requireContext(), "Session expired, please re-login", Toast.LENGTH_SHORT).show();
                return;
            }

            Expense e = (expenseToEdit != null) ? expenseToEdit : new Expense();
            e.amount = amt;
            e.category = cat;
            e.note = note;
            e.userId = userId;
            e.timestamp = selectedTimestamp;

            if (expenseToEdit == null) {
                db.expenseDao().insert(e);
                Toast.makeText(requireContext(), "Expense added! ✅", Toast.LENGTH_SHORT).show();
            } else {
                db.expenseDao().update(e);
                Toast.makeText(requireContext(), "Expense updated! ✅", Toast.LENGTH_SHORT).show();
            }

            dataSaved = true;
            dismiss();

        } catch (NumberFormatException ex) {
            Toast.makeText(requireContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        } catch (Exception ex) {
            Toast.makeText(requireContext(), "Save failed: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        // ★ Trigger refresh AFTER dismiss, on main thread via Handler
        if (dataSaved && onSaveCallback != null) {
            new Handler(Looper.getMainLooper()).post(onSaveCallback);
        }
    }
}
