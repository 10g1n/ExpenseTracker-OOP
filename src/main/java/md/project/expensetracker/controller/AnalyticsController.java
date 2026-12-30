package md.project.expensetracker.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import md.project.expensetracker.model.Account;
import md.project.expensetracker.model.Category;
import md.project.expensetracker.model.Transaction;
import md.project.expensetracker.service.TransactionService;
import md.project.expensetracker.service.impl.TransactionServiceImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AnalyticsController {
    @FXML
    private Label monthTitleLabel;
    @FXML
    private Label incomeLabel;
    @FXML
    private Label expenseLabel;
    @FXML
    private Label balanceLabel;
    @FXML
    private PieChart expensesPieChart;
    @FXML
    private ComboBox<YearMonth> monthComboBox;

    private List<Transaction> allTransactions;
    private Account currAccount;
    private final TransactionService transactionService = new TransactionServiceImpl();

    public void setData(Account account, List<Transaction> allTransactions) {
        this.currAccount = account;
        this.allTransactions = allTransactions;

        List<YearMonth> availableMonths = allTransactions.stream()
                .map(t -> YearMonth.from(t.getTransactionDate()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        monthComboBox.setItems(FXCollections.observableArrayList(availableMonths));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        monthComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(YearMonth ym) {
                return ym == null ? "" : ym.format(formatter);
            }

            @Override
            public YearMonth fromString(String string) {
                return (string == null || string.isEmpty()) ? null : YearMonth.parse(string, formatter);
            }
        });

        monthComboBox.valueProperty().addListener((_, _, newMonth) -> {
            if (newMonth != null) {
                updateAnalytics(newMonth);
            }
        });

        YearMonth currentMonth = YearMonth.now();
        if (availableMonths.contains(currentMonth)) {
            monthComboBox.setValue(currentMonth);
        } else if (!availableMonths.isEmpty()) {
            monthComboBox.setValue(availableMonths.getFirst());
        } else {
            updateAnalytics(currentMonth);
        }
    }

    private void updateAnalytics(YearMonth selectedMonth) {
        List<Transaction> monthTx = transactionService.getTransactionsByMonth(allTransactions, selectedMonth);
        String currency = currAccount.getCurrency().name();

        monthTitleLabel.setText("Overview — " + selectedMonth.getMonth().name());

        BigDecimal income = transactionService.calculateTotalIncome(monthTx);
        BigDecimal expense = transactionService.calculateTotalExpense(monthTx);
        BigDecimal balance = transactionService.calculateBalance(monthTx);

        incomeLabel.setText(income + " " + currency);
        expenseLabel.setText(expense + " " + currency);
        balanceLabel.setText(balance + " " + currency);

        Map<Category, BigDecimal> expensesByCategory = transactionService.getExpensesByCategory(monthTx);
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        expensesByCategory.forEach((category, total) ->
                pieData.add(new PieChart.Data(category.name(), total.doubleValue()))
        );
        expensesPieChart.setData(pieData);
    }

    public void goBack(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/project/expensetracker/view/main-view.fxml"));
        Parent root = loader.load();

        MainPageController mainController = loader.getController();
        mainController.setAccount(currAccount);

        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
        stage.show();
    }
}
