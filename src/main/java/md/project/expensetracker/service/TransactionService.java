package md.project.expensetracker.service;

import md.project.expensetracker.model.Category;
import md.project.expensetracker.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TransactionService {
    BigDecimal calculateTotalIncome(List<Transaction> transactions);
    BigDecimal calculateTotalExpense(List<Transaction> transactions);
    BigDecimal calculateBalance(List<Transaction> transactions); // income - expense
    Map<Category, BigDecimal> getExpensesByCategory(List<Transaction> transactions);
}
