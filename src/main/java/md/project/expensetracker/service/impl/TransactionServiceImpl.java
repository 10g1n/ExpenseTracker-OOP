package md.project.expensetracker.service.impl;

import md.project.expensetracker.model.Category;
import md.project.expensetracker.model.Transaction;
import md.project.expensetracker.model.TransactionType;
import md.project.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransactionServiceImpl implements TransactionService {

    @Override
    public BigDecimal calculateTotalIncome(List<Transaction> transactions) {
        BigDecimal totalIncome = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getTransactionType().equals(TransactionType.INCOME)) {
                totalIncome = totalIncome.add(transaction.getAmount());
            }
        }

        return totalIncome;
    }

    @Override
    public BigDecimal calculateTotalExpense(List<Transaction> transactions) {
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getTransactionType().equals(TransactionType.EXPENSE)) {
                totalExpense = totalExpense.add(transaction.getAmount());
            }
        }

        return totalExpense;
    }

    @Override
    public BigDecimal calculateBalance(List<Transaction> transactions) {
        BigDecimal totalIncome = calculateTotalIncome(transactions);
        BigDecimal totalExpense = calculateTotalExpense(transactions);

        return totalIncome.subtract(totalExpense);
    }

    @Override
    public Map<Category, BigDecimal> getExpensesByCategory(List<Transaction> transactions) {
        Map<Category, BigDecimal> expenseByCategory = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getTransactionType() == TransactionType.EXPENSE) {
                expenseByCategory.merge(
                        transaction.getTransactionCategory(),
                        transaction.getAmount(),
                        BigDecimal::add
                );
            }
        }

        return expenseByCategory;
    }

    @Override
    public List<Transaction> getCurrentMonthTransactions(List<Transaction> transactions) {
        YearMonth currentMonth = YearMonth.now();
        return transactions.stream()
                .filter(t -> YearMonth.from(t.getTransactionDate()).equals(currentMonth))
                .toList();
    }

    @Override
    public List<Transaction> getTransactionsByMonth(List<Transaction> transactions, YearMonth month) {
        return transactions.stream()
                .filter(t -> YearMonth.from(t.getTransactionDate()).equals(month))
                .toList();
    }
}
