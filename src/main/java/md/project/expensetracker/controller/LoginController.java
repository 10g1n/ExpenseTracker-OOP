package md.project.expensetracker.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import md.project.expensetracker.db.AccountDAO;
import md.project.expensetracker.model.Account;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;

public class LoginController {
    @FXML
    TextField usernameField;
    @FXML
    PasswordField passwordField;
    @FXML
    Button loginButton;
    @FXML
    Button signupButton;
    @FXML
    Label usernameErrorLabel;
    @FXML
    Label passwordErrorLabel;

    private Parent root;
    private Stage stage;
    private Scene scene;

    private final AccountDAO accountDAO = new AccountDAO();

    public LoginController() {
    }

    public void login(ActionEvent e) throws IOException {
        passwordErrorLabel.setText("");
        usernameErrorLabel.setText("");

        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty()) {
            usernameErrorLabel.setText("Enter your username!");
            return;
        }

        if (password.isEmpty()) {
            passwordErrorLabel.setText("Enter your password!");
            return;
        }

        Account account = accountDAO.findByUsername(username);

        if (account == null) {
            usernameErrorLabel.setText("Username not found!");
            return;
        }

        if (BCrypt.checkpw(passwordField.getText(), account.getPassword())) {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/project/expensetracker/view/main-view.fxml"));
            root = loader.load();

//                MainPageController mainController = loader.getController();

//                mainController.setUserData(DataBaseConnector.getNameByUserName(userName));
//
//                mainController.setTransactionInfo(userName);

            stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } else {
            passwordErrorLabel.setText("Wrong password!");
        }
    }

    public void signup(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/project/expensetracker/view/signup-view.fxml"));
        root = loader.load();

        stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.centerOnScreen();
        stage.setScene(scene);
        stage.show();
    }
}
