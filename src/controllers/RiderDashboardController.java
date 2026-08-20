package controllers;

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
import model.*;
import application.DatabaseContext;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RiderDashboardController {

    @FXML private Label lblWelcome;
    @FXML private TableView<Order> tblRiderOrders;
    @FXML private TableColumn<Order, String> colOrderCode;
    @FXML private TableColumn<Order, String> colCustomer;
    @FXML private TableColumn<Order, String> colAddress;
    @FXML private TableColumn<Order, String> colStatus;

    private Rider currentRider;

    // This method is called by LoginController to inject the rider object
    public void setRider(Rider rider) {
        this.currentRider = rider;
        lblWelcome.setText("שלום " + currentRider.getFirstName());
        loadRiderOrders();
    }

    @FXML
    public void initialize() {
        // These strings match the getter methods in your Order.java exactly
        colOrderCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerCode"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("restaurantCode")); 
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadRiderOrders() {
        ObservableList<Order> riderOrders = FXCollections.observableArrayList(
            DatabaseContext.getInstance().getRiderOrders(currentRider.getCode())
        );
        tblRiderOrders.setItems(riderOrders);
    }

    @FXML
    void handleCompleteOrder(ActionEvent event) {
        Order selected = tblRiderOrders.getSelectionModel().getSelectedItem();
        if (selected != null) {
            
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); 
            
            selected.setDeliveredDate(today); 
            selected.setStatus("delivered");  
            
            tblRiderOrders.refresh();
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("עדכון סטטוס");
            alert.setHeaderText(null);
            alert.setContentText("ההזמנה עודכנה כהושלמה בהצלחה!");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("שגיאה");
            alert.setContentText("אנא בחר הזמנה מהטבלה.");
            alert.showAndWait();
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/LoginPage.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("כניסה למערכת");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}