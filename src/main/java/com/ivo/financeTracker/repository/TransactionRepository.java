package com.ivo.financeTracker.repository;

import com.ivo.financeTracker.entity.Transaction;
import com.ivo.financeTracker.entity.Transaction.TransactionType;
import com.ivo.financeTracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // All transactions for a user, newest first
    List<Transaction> findByUserOrderByDateDesc(User user);

    // Filter by type
    List<Transaction> findByUserAndTypeOrderByDateDesc(User user, TransactionType type);

    // Filter by date range
    List<Transaction> findByUserAndDateBetweenOrderByDateDesc(User user, LocalDate from, LocalDate to);

    // Filter by date range + type
    List<Transaction> findByUserAndTypeAndDateBetweenOrderByDateDesc(
            User user, TransactionType type, LocalDate from, LocalDate to);

    // Today's transactions
    List<Transaction> findByUserAndDateOrderByDateDesc(User user, LocalDate date);

    // Sum of all income this month
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = 'INCOME' " +
           "AND MONTH(t.date) = MONTH(CURRENT_DATE) AND YEAR(t.date) = YEAR(CURRENT_DATE)")
    BigDecimal sumIncomeThisMonth(@Param("user") User user);

    // Sum of all expenses this month
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = 'EXPENSE' " +
           "AND MONTH(t.date) = MONTH(CURRENT_DATE) AND YEAR(t.date) = YEAR(CURRENT_DATE)")
    BigDecimal sumExpensesThisMonth(@Param("user") User user);
}
