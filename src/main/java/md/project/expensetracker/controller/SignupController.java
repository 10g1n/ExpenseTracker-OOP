package md.project.expensetracker.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import md.project.expensetracker.db.AccountDAO;
import md.project.expensetracker.model.Account;
import md.project.expensetracker.model.Currency;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Slf4j
public class SignupController {
    @FXML
    TextField usernameField;
    @FXML
    PasswordField passwordField;
    @FXML
    TextField emailField;
    @FXML
    Label errorLabel;
    @FXML
    Button signUpButton;
    @FXML
    ComboBox<Currency> currencies;

    private final AccountDAO accountDAO = new AccountDAO();

    public SignupController() {
    }

    @FXML
    public void initialize() {
        currencies.getItems().addAll(Currency.EUR, Currency.GBP, Currency.MDL, Currency.USD, Currency.RON);
        currencies.setValue(Currency.MDL);
    }

    public void signup(ActionEvent e) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();

        if (username.isEmpty()) {
            errorLabel.setText("Enter your username!");
            return;
        }

        if (password.isEmpty()) {
            errorLabel.setText("Enter your password!");
            return;
        }

        if (email.isEmpty()) {
            errorLabel.setText("Enter your email!");
            return;
        }

        Account newAccount = Account.builder()
                .accountId(UUID.randomUUID())
                .username(username)
                .email(email)
                .createdAt(LocalDate.now())
                .password(password)
                .currency(currencies.getValue())
                .build();

        accountDAO.save(newAccount);

        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/md/project/expensetracker/view/main-view.fxml")));
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();

            Stage signUpStage = (Stage) ((Node) e.getSource()).getScene().getWindow(); // these two lines close the current stage after the user signs up
            signUpStage.close();
        } catch (IOException ex) {
            log.error(ex.getMessage());
        }
    }
}
