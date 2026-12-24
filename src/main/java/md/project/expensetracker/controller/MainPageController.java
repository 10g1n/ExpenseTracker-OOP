package md.project.expensetracker.controller;

import md.project.expensetracker.db.TransactionDAO;
import md.project.expensetracker.model.Account;
import md.project.expensetracker.model.Transaction;

import java.util.List;

public class MainPageController {
    private Account currAccount;
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void setAccount(Account account) {
        this.currAccount = account;
    }

    public void loadTransactions() {
        List<Transaction> transactions = transactionDAO.findByAccountId(this.currAccount.getAccountId());
        // set the table view to display the transactions
    }
}
