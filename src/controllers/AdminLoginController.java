package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class AdminLoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

   
    @FXML
    void handleLogin(ActionEvent event) {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if ("admin".equals(username) && "12345".equals(password)) {
            lblError.setText(""); 
            
            navigateToScreen(event, "/views/AdminDashboard.fxml", "מסך מנהל מערכת");
        } else {
            lblError.setText("שם משתמש או סיסמה שגויים!");
        }
    }

  
    @FXML
    void handleBack(ActionEvent event) {
        navigateToScreen(event, "/views/MainPage.fxml", "מסך פתיחה");
    }

   
    private void navigateToScreen(ActionEvent event, String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading screen: " + fxmlPath);
            e.printStackTrace();
        }
    }
}