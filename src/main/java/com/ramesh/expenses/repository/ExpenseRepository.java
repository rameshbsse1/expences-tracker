package com.ramesh.expenses.repository;

import com.ramesh.expenses.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByCategoryIgnoreCase(String category);

    List<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to);

    List<Expense> findByCategoryIgnoreCaseAndExpenseDateBetween(
            String category, LocalDate from, LocalDate to);
}
