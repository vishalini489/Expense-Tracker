package com.expensetracker.service;

import com.expensetracker.dto.ExpenseDTO;
import com.expensetracker.dto.SummaryDTO;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    // ─── GET ALL ────────────────────────────────────────────────
    public List<ExpenseDTO> getAllExpenses() {
        return expenseRepository.findAllByOrderByExpenseDateDesc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ─── GET BY ID ──────────────────────────────────────────────
    public ExpenseDTO getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
        return toDTO(expense);
    }

    // ─── SEARCH & FILTER ────────────────────────────────────────
    public List<ExpenseDTO> searchExpenses(String search, String category,
                                           LocalDate startDate, LocalDate endDate) {
        List<Expense> results;

        // FIX: Handle all combinations of filters properly
        if (search != null && !search.isBlank()) {
            results = expenseRepository.findByTitleContainingIgnoreCaseOrderByExpenseDateDesc(search.trim());
        } else if (category != null && !category.isBlank() && startDate != null && endDate != null) {
            results = expenseRepository
                    .findByCategoryIgnoreCaseAndExpenseDateBetweenOrderByExpenseDateDesc(
                            category, startDate, endDate);
        } else if (category != null && !category.isBlank()) {
            results = expenseRepository
                    .findByCategoryIgnoreCaseOrderByExpenseDateDesc(category);
        } else if (startDate != null && endDate != null) {
            results = expenseRepository
                    .findByExpenseDateBetweenOrderByExpenseDateDesc(startDate, endDate);
        } else {
            results = expenseRepository.findAllByOrderByExpenseDateDesc();
        }

        return results.stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ─── CREATE ─────────────────────────────────────────────────
    @Transactional
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        log.debug("Creating expense: {}", dto.getTitle());
        // FIX: timestamps are handled by @PrePersist — no need to set them here
        Expense expense = toEntity(dto);
        Expense saved = expenseRepository.save(expense);
        return toDTO(saved);
    }

    // ─── UPDATE ─────────────────────────────────────────────────
    @Transactional
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        log.debug("Updating expense id={}", id);
        Expense existing = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));

        // FIX: Only update mutable fields; preserve id and createdAt
        existing.setTitle(dto.getTitle());
        existing.setAmount(dto.getAmount());
        existing.setCategory(dto.getCategory());
        existing.setExpenseDate(dto.getExpenseDate());
        existing.setPaymentMethod(dto.getPaymentMethod());
        existing.setNotes(dto.getNotes());
        // updatedAt handled by @PreUpdate

        return toDTO(expenseRepository.save(existing));
    }

    // ─── DELETE ─────────────────────────────────────────────────
    @Transactional
    public void deleteExpense(Long id) {
        log.debug("Deleting expense id={}", id);
        // FIX: Check existence first and throw 404 instead of silent no-op
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense", id);
        }
        expenseRepository.deleteById(id);
    }

    // ─── SUMMARY ────────────────────────────────────────────────
    public SummaryDTO getSummary() {
        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue();
        int currentYear  = now.getYear();
        int prevMonth    = now.minusMonths(1).getMonthValue();
        int prevYear     = now.minusMonths(1).getYear();

        BigDecimal total          = expenseRepository.findTotalAmount();
        BigDecimal thisMonthTotal = expenseRepository.findTotalByMonthAndYear(currentMonth, currentYear);
        BigDecimal lastMonthTotal = expenseRepository.findTotalByMonthAndYear(prevMonth, prevYear);
        long       count          = expenseRepository.count();

        // Category breakdown
        Map<String, BigDecimal> categoryMap = new LinkedHashMap<>();
        expenseRepository.findAmountGroupedByCategory()
                .forEach(row -> categoryMap.put((String) row[0], (BigDecimal) row[1]));

        // Payment method breakdown
        Map<String, BigDecimal> paymentMap = new LinkedHashMap<>();
        expenseRepository.findAmountGroupedByPaymentMethod()
                .forEach(row -> paymentMap.put((String) row[0], (BigDecimal) row[1]));

        // Monthly trend (last 6 months)
        LocalDate sixMonthsAgo = now.minusMonths(5).withDayOfMonth(1);
        Map<String, BigDecimal> monthlyMap = new LinkedHashMap<>();
        expenseRepository.findMonthlyTrendSince(sixMonthsAgo)
                .forEach(row -> monthlyMap.put((String) row[0], (BigDecimal) row[1]));

        return SummaryDTO.builder()
                .totalExpenses(total)
                .thisMonthTotal(thisMonthTotal)
                .lastMonthTotal(lastMonthTotal)
                .totalCount(count)
                .categoryBreakdown(categoryMap)
                .monthlyTrend(monthlyMap)
                .paymentMethodBreakdown(paymentMap)
                .build();
    }

    // ─── MAPPERS ────────────────────────────────────────────────
    // FIX: Centralized mapping prevents scattered null-pointer issues
    private ExpenseDTO toDTO(Expense e) {
        return ExpenseDTO.builder()
                .id(e.getId())
                .title(e.getTitle())
                .amount(e.getAmount())
                .category(e.getCategory())
                .expenseDate(e.getExpenseDate())
                .paymentMethod(e.getPaymentMethod())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private Expense toEntity(ExpenseDTO dto) {
        return Expense.builder()
                .title(dto.getTitle())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .expenseDate(dto.getExpenseDate())
                .paymentMethod(dto.getPaymentMethod())
                .notes(dto.getNotes())
                .build();
    }
}
