package com.ramesh.expenses.dto;

import java.math.BigDecimal;
import java.util.Map;

public class ExpenseSummary {

    private String month;
    private BigDecimal total;
    private Map<String, BigDecimal> byCategory;

    public ExpenseSummary() {
    }

    public ExpenseSummary(String month, BigDecimal total, Map<String, BigDecimal> byCategory) {
        this.month = month;
        this.total = total;
        this.byCategory = byCategory;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Map<String, BigDecimal> getByCategory() {
        return byCategory;
    }

    public void setByCategory(Map<String, BigDecimal> byCategory) {
        this.byCategory = byCategory;
    }
}
