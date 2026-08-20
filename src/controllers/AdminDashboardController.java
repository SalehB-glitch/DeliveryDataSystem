package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import model.DeliveryDataBase;
import utils.DataManager;

import java.io.IOException;

import application.DatabaseContext;

public class AdminDashboardController {

    @FXML
    void handleManageCustomers(ActionEvent event) {
        navigateToScreen(event, "/views/ManageCustomers.fxml", "ניהול לקוחות");
    }

    @FXML
    void handleManageRestaurants(ActionEvent event) {
        navigateToScreen(event, "/views/ManageRestaurants.fxml", "ניהול מסעדות");
    }

    @FXML
    void handleManageOrders(ActionEvent event) {
        navigateToScreen(event, "/views/ManageOrders.fxml", "ניהול הזמנות");
    }

    @FXML
    void handleManageCouriers(ActionEvent event) {
        navigateToScreen(event, "/views/ManageCouriers.fxml", "ניהול שליחים");
    }

    @FXML
    void handleManageRestAdmins(ActionEvent event) {
        navigateToScreen(event, "/views/ManageRestAdmins.fxml", "ניהול מנהלי מסעדות");
    }

    @FXML
    void handleReports(ActionEvent event) {
        navigateToScreen(event, "/views/ReportsAndSorting.fxml", "דוחות ומיונים");
    }


 
    @FXML
    void handleSaveData(ActionEvent event) {
        boolean ok = application.DatabaseContext.getInstance().saveData();
        showAlert(ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, "שמירת נתונים", ok ? "הנתונים נשמרו בהצלחה." : "השמירה נכשלה. לא הוצגה הודעת הצלחה.");
    }
    @FXML
    void handleLoadData(ActionEvent event) {
        boolean ok = application.DatabaseContext.getInstance().loadData();
        showAlert(ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, "טעינת נתונים", ok ? "הנתונים נטענו בהצלחה." : "הטעינה נכשלה או שאין קבצי נתונים.");
        

    }
    @FXML
    void handleLogout(ActionEvent event) {
        navigateToScreen(event, "/views/MainPage.fxml", "מסך פתיחה");
    }

   
    private void navigateToScreen(ActionEvent event, String fxmlPath, String title) {
        try {
            java.net.URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.err.println("CRITICAL ERROR: Java cannot find the file! Make sure " + fxmlPath + " is saved in the exact same folder as your other working FXML files.");
                return; 
            }
            
            // Step 2: Try to load it
            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
            
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: The file was found, but it has a broken line inside it!");
            e.printStackTrace(); 
        }
    }

  
    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}