package controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import java.io.IOException;

public class MainPageController {

    @FXML
    private Button btnAdminLogin;

    @FXML
    private Button btnUserLogin;

    @FXML
    private Button btnExit;

    @FXML
    void handleAdminLogin(ActionEvent event) {
        navigateToScreen(event, "/views/AdminLogin.fxml", "התחברות מנהל מערכת");
    }

    @FXML
    void handleUserLogin(ActionEvent event) {
        navigateToScreen(event, "/views/LoginPage.fxml", "כניסה למערכת");
    }

    @FXML
    void handleExit(ActionEvent event) {
        System.out.println("Closing Food Delivery System...");
        Platform.exit();
        System.exit(0);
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