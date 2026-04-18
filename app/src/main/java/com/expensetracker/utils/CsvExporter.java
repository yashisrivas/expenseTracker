package com.expensetracker.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.expensetracker.model.Expense;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class CsvExporter {
    public static void export(Context context, List<Expense> expenses) {
        try {
            File dir = new File(context.getExternalFilesDir(null), "Exports");
            if (!dir.exists()) dir.mkdirs();
            
            File file = new File(dir, "expenses_export.csv");
            FileWriter writer = new FileWriter(file);
            writer.write("Date,Category,Amount,Note\n");
            
            for (Expense e : expenses) {
                String date = DateUtils.formatTimestamp(e.timestamp).replace(",", " ");
                // ★ FIX: Null-safe note handling
                String note = (e.note != null) ? e.note.replace(",", " ") : "";
                writer.write(date + "," + e.category + "," + e.amount + "," + note + "\n");
            }
            writer.flush();
            writer.close();
            
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            context.startActivity(Intent.createChooser(intent, "Share Export"));
            
        } catch (Exception e) {
            Toast.makeText(context, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
