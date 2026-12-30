package md.project.expensetracker.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import md.project.expensetracker.db.TransactionDAO;
import md.project.expensetracker.model.Account;
import md.project.expensetracker.model.Category;
import md.project.expensetracker.model.Transaction;
import md.project.expensetracker.model.TransactionType;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class MainPageController {
    private Account currAccount;
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label currentDate;
    @FXML
    private Button logoutButton;
    @FXML
    private TableView<Transaction> transactionsTable;
    @FXML
    private TableColumn<Transaction, LocalDate> dateColumn;
    @FXML
    private TableColumn<Transaction, TransactionType> typeColumn;
    @FXML
    private TableColumn<Transaction, Category> categoryColumn;
    @FXML
    private TableColumn<Transaction, BigDecimal> amountColumn;
    @FXML
    private TableColumn<Transaction, String> descriptionColumn;

    @FXML
    private TextField amountField;
    @FXML
    private ComboBox<TransactionType> typeComboBox;
    @FXML
    private ComboBox<Category> categoryComboBox;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField descriptionField;
    @FXML
    private Button addTransaction;
    @FXML
    private Button analyticsButton;

    @FXML
    public void initialize() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("transactionCategory"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        transactionsTable.setItems(transactionList);

        typeComboBox.setItems(FXCollections.observableArrayList(TransactionType.values()));
        categoryComboBox.setItems(FXCollections.observableArrayList(Category.values()));
        datePicker.setValue(LocalDate.now());
    }

    public void setAccount(Account account) {
        LocalDate localDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM uuuu");
        String localDateFormatted = localDate.format(formatter);

        currentDate.setText(localDateFormatted);

        this.currAccount = account;
        loadTransactions();
        welcomeLabel.setText("Welcome, " + account.getUsername());
    }

    public void loadTransactions() {
        if (this.currAccount == null) {
            return;
        }
        List<Transaction> transactions = transactionDAO.findByAccountId(this.currAccount.getAccountId());
        transactionList.setAll(transactions != null ? transactions : List.of());
    }

    @FXML
    private void handleAddTransaction() {
        String amountText = amountField.getText().trim();
        TransactionType type = typeComboBox.getValue();
        Category category = categoryComboBox.getValue();
        LocalDate date = datePicker.getValue();
        String description = descriptionField.getText().trim();

        if (amountText.isEmpty() || type == null || category == null || date == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Complete all the fields!");
            alert.showAndWait();
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Invalid amount!");
            alert.showAndWait();
            return;
        }

        Transaction transaction = Transaction.builder()
                .transactionId(UUID.randomUUID())
                .accountId(currAccount.getAccountId())
                .amount(amount)
                .transactionType(type)
                .transactionCategory(category)
                .transactionDate(date)
                .description(description)
                .build();

        transactionDAO.save(transaction);
        transactionList.addFirst(transaction);

        amountField.clear();
        descriptionField.clear();
    }

    public void logout(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/project/expensetracker/view/login-view.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
        stage.show();
    }

    public void openAnalytics(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/project/expensetracker/view/analytics-view.fxml"));
        Parent root = loader.load();

        AnalyticsController analyticsController = loader.getController();
        analyticsController.setData(currAccount, transactionList);

        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
        stage.show();
    }
}
