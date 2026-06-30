package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Filter by category
    List<Expense> findByCategoryIgnoreCaseOrderByExpenseDateDesc(String category);

    // Filter by date range
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDesc(LocalDate start, LocalDate end);

    // Filter by category AND date range
    List<Expense> findByCategoryIgnoreCaseAndExpenseDateBetweenOrderByExpenseDateDesc(
            String category, LocalDate start, LocalDate end);

    // All expenses sorted by date DESC
    List<Expense> findAllByOrderByExpenseDateDesc();

    // Search by title (FIX: case-insensitive search)
    List<Expense> findByTitleContainingIgnoreCaseOrderByExpenseDateDesc(String title);

    // Total amount sum
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
    BigDecimal findTotalAmount();

    // Sum by category
    // FIX: Returns Object[] — mapped in service layer to avoid Tuple dependency issues
    @Query("SELECT e.category, COALESCE(SUM(e.amount), 0) FROM Expense e GROUP BY e.category ORDER BY SUM(e.amount) DESC")
    List<Object[]> findAmountGroupedByCategory();

    // Sum by payment method
    @Query("SELECT e.paymentMethod, COALESCE(SUM(e.amount), 0) FROM Expense e GROUP BY e.paymentMethod")
    List<Object[]> findAmountGroupedByPaymentMethod();

    // Monthly trend (last 6 months)
    @Query("SELECT FUNCTION('DATE_FORMAT', e.expenseDate, '%Y-%m'), COALESCE(SUM(e.amount), 0) " +
           "FROM Expense e " +
           "WHERE e.expenseDate >= :startDate " +
           "GROUP BY FUNCTION('DATE_FORMAT', e.expenseDate, '%Y-%m') " +
           "ORDER BY FUNCTION('DATE_FORMAT', e.expenseDate, '%Y-%m') ASC")
    List<Object[]> findMonthlyTrendSince(@Param("startDate") LocalDate startDate);

    // This month total
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
           "WHERE FUNCTION('MONTH', e.expenseDate) = :month AND FUNCTION('YEAR', e.expenseDate) = :year")
    BigDecimal findTotalByMonthAndYear(@Param("month") int month, @Param("year") int year);
}
