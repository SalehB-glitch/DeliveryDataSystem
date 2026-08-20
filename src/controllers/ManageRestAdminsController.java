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
import java.io.IOException;
import java.util.ArrayList;

import application.DatabaseContext; 
import model.DeliveryDataBase;
import admin.RestAdmin; 

public class ManageRestAdminsController {

    @FXML private TableView<RestAdmin> tblAdmins;
    @FXML private TableColumn<RestAdmin, String> colCode;
    @FXML private TableColumn<RestAdmin, String> colFirstName;
    @FXML private TableColumn<RestAdmin, String> colUsername;
    @FXML private TableColumn<RestAdmin, Integer> colManagedCount; 

    // Form fields
    @FXML private TextField txtFirstName;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    
    // Action fields
    @FXML private TextField txtAdminCodeToAssign;
    @FXML private TextField txtSearchAdmin;
    @FXML private TextField txtRestaurantCodeToAssign;
    
    @FXML private Label lblMessage;

    // Pulling the persistent database
    private DeliveryDataBase database = DatabaseContext.getInstance(); 
    
    private ObservableList<RestAdmin> adminObservableList;

    @FXML
    public void initialize() {
        // Mapping TableColumns
        colCode.setCellValueFactory(new PropertyValueFactory<>("code")); 
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));

        colManagedCount.setCellFactory(column -> new TableCell<RestAdmin, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    RestAdmin currentAdmin = getTableRow().getItem();
                    // Maps exactly to your getRestaurantCount() method!
                    setText(String.valueOf(currentAdmin.getRestaurantCount()));
                }
            }
        });

        refreshTable();
    }

    private void refreshTable() {
        adminObservableList = FXCollections.observableArrayList(database.getRestAdmins());
        tblAdmins.setItems(adminObservableList);
        tblAdmins.refresh(); 
    }

    @FXML
    void handleAddAdmin(ActionEvent event) {
        String firstName = txtFirstName.getText();
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (firstName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showMessage("שגיאה: נא למלא את כל השדות.", false);
            return;
        }

        // Now using your exact constructor
        RestAdmin newAdmin = new RestAdmin(firstName, username, password);
        
        if (database.addRestAdmin(newAdmin)) {
            showMessage("מנהל מסעדה נוסף בהצלחה!", true);
            refreshTable();
            txtFirstName.clear();
            txtUsername.clear();
            txtPassword.clear();
        } else {
            showMessage("שגיאה: שם משתמש כבר קיים במערכת.", false);
        }
    }

    @FXML
    void handleSearchAdmin(ActionEvent event) {
        String q = txtSearchAdmin.getText().trim();
        RestAdmin found = null;
        for (RestAdmin a : database.getRestAdmins()) if (a.getCode().equalsIgnoreCase(q) || a.getUsername().equalsIgnoreCase(q)) { found = a; break; }
        if (found == null) showMessage("מנהל מסעדה לא נמצא.", false);
        else { tblAdmins.getSelectionModel().select(found); tblAdmins.scrollTo(found); showMessage("נמצא: " + found.getUsername(), true); }
    }

    @FXML
    void handleAssignRestaurant(ActionEvent event) {
        String adminCode = txtAdminCodeToAssign.getText();
        String restCode = txtRestaurantCodeToAssign.getText();

        if (adminCode.isEmpty() || restCode.isEmpty()) {
            showMessage("נא להזין קוד מנהל וקוד מסעדה.", false);
            return;
        }

        boolean success = database.assignRestaurantToRestAdmin(adminCode, restCode);
        
        if (success) {
            showMessage("המסעדה שויכה בהצלחה למנהל!", true);
            tblAdmins.refresh(); 
            txtAdminCodeToAssign.clear();
            txtRestaurantCodeToAssign.clear();
        } else {
            showMessage("שגיאה בשיוך. ודא שהקודים תקינים ושלא שויך כבר.", false);
        }
    }

    private void showMessage(String msg, boolean isSuccess) {
        lblMessage.setText(msg);
        lblMessage.setTextFill(isSuccess ? javafx.scene.paint.Color.GREEN : javafx.scene.paint.Color.RED);
    }

    @FXML
    void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/AdminDashboard.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("מסך מנהל מערכת");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}