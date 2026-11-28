package com.ramesh.expenses.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndSummariseExpense() throws Exception {
        String body = """
                {
                  "amount": 250.00,
                  "category": "food",
                  "expenseDate": "2026-11-10",
                  "description": "Groceries",
                  "paymentMethod": "upi"
                }
                """;

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.amount").value(250.00))
                .andExpect(jsonPath("$.category").value("food"));

        mockMvc.perform(get("/api/expenses/summary")
                        .param("month", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-11"))
                .andExpect(jsonPath("$.total").value(250.00))
                .andExpect(jsonPath("$.byCategory.food").value(250.00));
    }

    @Test
    void getMissingExpenseReturns404() throws Exception {
        mockMvc.perform(get("/api/expenses/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidAmountReturns400() throws Exception {
        String body = """
                {
                  "amount": 0,
                  "category": "food",
                  "expenseDate": "2026-11-10"
                }
                """;

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
