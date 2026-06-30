package com.expensetracker.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryDTO {

    private BigDecimal totalExpenses;
    private BigDecimal thisMonthTotal;
    private BigDecimal lastMonthTotal;
    private long totalCount;
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, BigDecimal> monthlyTrend;
    private Map<String, BigDecimal> paymentMethodBreakdown;
}
