package com.expensetracker.controller;

import com.expensetracker.dto.ApiResponse;
import com.expensetracker.dto.ExpenseDTO;
import com.expensetracker.dto.SummaryDTO;
import com.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Slf4j
// FIX: CORS is handled globally in CorsConfig — do NOT add @CrossOrigin here (double-CORS causes issues)
public class ExpenseController {

    private final ExpenseService expenseService;

    // ─── GET ALL / SEARCH ────────────────────────────────────────
    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseDTO>>> getExpenses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            // FIX: @DateTimeFormat needed to parse LocalDate from query string
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<ExpenseDTO> expenses = expenseService.searchExpenses(search, category, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(expenses, "Expenses fetched successfully"));
    }

    // ─── GET BY ID ───────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseDTO>> getExpenseById(@PathVariable Long id) {
        ExpenseDTO expense = expenseService.getExpenseById(id);
        return ResponseEntity.ok(ApiResponse.success(expense, "Expense fetched successfully"));
    }

    // ─── CREATE ──────────────────────────────────────────────────
    @PostMapping
    // FIX: Return 201 Created (not 200 OK) for new resources
    public ResponseEntity<ApiResponse<ExpenseDTO>> createExpense(
            @Valid @RequestBody ExpenseDTO dto) {
        ExpenseDTO created = expenseService.createExpense(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Expense created successfully"));
    }

    // ─── UPDATE ──────────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseDTO>> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseDTO dto) {
        ExpenseDTO updated = expenseService.updateExpense(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Expense updated successfully"));
    }

    // ─── DELETE ──────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    // FIX: Return 200 with message (not 204 No Content) so frontend can show toast
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Expense deleted successfully"));
    }

    // ─── SUMMARY / DASHBOARD ─────────────────────────────────────
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<SummaryDTO>> getSummary() {
        SummaryDTO summary = expenseService.getSummary();
        return ResponseEntity.ok(ApiResponse.success(summary, "Summary fetched successfully"));
    }
}
