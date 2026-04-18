package com.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.expensetracker.model.Expense;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Insert
    void insert(Expense expense);
    
    @Update
    void update(Expense expense);
    
    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses WHERE userId = :uId ORDER BY timestamp DESC")
    List<Expense> getAllForUser(int uId);
    
    @Query("SELECT * FROM expenses WHERE userId = :uId AND timestamp >= :startTime ORDER BY timestamp DESC")
    List<Expense> getFromTimestamp(int uId, long startTime);

    @Query("SELECT * FROM expenses WHERE userId = :uId AND timestamp >= :startTime AND timestamp < :endTime ORDER BY timestamp DESC")
    List<Expense> getFromTimestampRange(int uId, long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE userId = :uId AND timestamp >= :startTime")
    double getSumFromTimestamp(int uId, long startTime);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE userId = :uId")
    double getTotalSum(int uId);

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE userId = :uId GROUP BY category ORDER BY total DESC")
    List<CategoryStat> getStats(int uId);

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE userId = :uId AND timestamp >= :startTime GROUP BY category ORDER BY total DESC")
    List<CategoryStat> getStatsFromTimestamp(int uId, long startTime);
    
    class CategoryStat {
        public String category;
        public double total;
    }
}