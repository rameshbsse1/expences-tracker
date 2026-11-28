package com.ramesh.expenses.service;

import com.ramesh.expenses.dto.ExpenseRequest;
import com.ramesh.expenses.dto.ExpenseSummary;
import com.ramesh.expenses.model.Expense;
import com.ramesh.expenses.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Expense create(ExpenseRequest request) {
        Expense expense = new Expense(
                request.getAmount(),
                request.getCategory(),
                request.getExpenseDate(),
                request.getDescription(),
                request.getPaymentMethod());
        return repository.save(expense);
    }

    @Transactional(readOnly = true)
    public List<Expense> list(String category, LocalDate from, LocalDate to) {
        if (category != null && !category.isBlank() && from != null && to != null) {
            return repository.findByCategoryIgnoreCaseAndExpenseDateBetween(category, from, to);
        }
        if (category != null && !category.isBlank()) {
            return repository.findByCategoryIgnoreCase(category);
        }
        if (from != null && to != null) {
            return repository.findByExpenseDateBetween(from, to);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Expense getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    public Expense update(Long id, ExpenseRequest request) {
        Expense expense = getById(id);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setPaymentMethod(request.getPaymentMethod());
        return repository.save(expense);
    }

    public void delete(Long id) {
        Expense expense = getById(id);
        repository.delete(expense);
    }

    @Transactional(readOnly = true)
    public ExpenseSummary summary(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<Expense> expenses = repository.findByExpenseDateBetween(from, to);

        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();
        for (Expense expense : expenses) {
            byCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
        }

        return new ExpenseSummary(month.toString(), total, byCategory);
    }
}
