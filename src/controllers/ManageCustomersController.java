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

import application.DatabaseContext;
import model.DeliveryDataBase;
import model.Customer;

public class ManageCustomersController {

    @FXML private TableView<Customer> tblCustomers;
    @FXML private TableColumn<Customer, String> colCode;
    @FXML private TableColumn<Customer, String> colFirstName;
    @FXML private TableColumn<Customer, String> colLastName;
    @FXML private TableColumn<Customer, String> colEmail;
    @FXML private TableColumn<Customer, String> colPhone;
    @FXML private TableColumn<Customer, Double> colBalance;

    // Form fields for new customer
    @FXML private TextField txtFirstName;
    @FXML private TextField txtLastName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtStreet;
    @FXML private TextField txtCity;
    @FXML private TextField txtZipCode;
    
    // Action fields
    @FXML private TextField txtSearchCode;
    @FXML private TextField txtAmount;
    @FXML private Label lblMessage;

    // TODO: Connect this to your single shared DeliveryDataBase instance
    private DeliveryDataBase database = DatabaseContext.getInstance();
    
    private ObservableList<Customer> customerObservableList;

    @FXML
    public void initialize() {
        // Mapping TableColumns to Customer class fields
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber")); 
        colBalance.setCellValueFactory(new PropertyValueFactory<>("balance"));

        refreshTable();
    }

    private void refreshTable() {
        customerObservableList = FXCollections.observableArrayList(database.getCustomers());
        tblCustomers.setItems(customerObservableList);
    }

    @FXML
    void handleAddCustomer(ActionEvent event) {
        try {
            // Using your exact Customer constructor
            Customer newCustomer = new Customer(
                txtFirstName.getText(), 
                txtLastName.getText(), 
                txtEmail.getText(),
                txtPhone.getText(),
                0.0, // Default starting balance
                txtStreet.getText(),
                txtCity.getText(),
                txtZipCode.getText()
            );
            
            if (database.addCustomer(newCustomer)) {
                lblMessage.setText("לקוח נוסף בהצלחה! קוד לקוח: " + newCustomer.getCode());
                lblMessage.setTextFill(javafx.scene.paint.Color.GREEN);
                refreshTable();
                clearFields();
            } else {
                lblMessage.setText("שגיאה: לא ניתן להוסיף לקוח.");
                lblMessage.setTextFill(javafx.scene.paint.Color.RED);
            }
        } catch (Exception e) {
            lblMessage.setText("שגיאה בנתונים שהוזנו. ודא שכל השדות מלאים.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
        }
    }

    @FXML
    void handleSearchCustomer(ActionEvent event) {
        String searchCode = txtSearchCode.getText();
        Customer found = database.findCustomerByCode(searchCode);
        
        if (found != null) {
            lblMessage.setText("לקוח נמצא: " + found.getFirstName() + " " + found.getLastName());
            lblMessage.setTextFill(javafx.scene.paint.Color.BLUE);
            
            // Highlight in table
            tblCustomers.getSelectionModel().select(found);
            tblCustomers.scrollTo(found);
        } else {
            lblMessage.setText("לקוח עם קוד " + searchCode + " לא נמצא.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
        }
    }

    @FXML
    void handleDeposit(ActionEvent event) {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("אנא בחר לקוח מהטבלה קודם.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
            return;
        }
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            if (amount > 0) {
                // 1. Update the math in the background
                selected.setBalance(selected.getBalance() + amount);
                
                // 2. FORCE JavaFX to redraw the table to show the new number!
                tblCustomers.refresh(); 
                
                lblMessage.setText("הופקדו " + amount + " ש\"ח ליתרה של " + selected.getFirstName());
                lblMessage.setTextFill(javafx.scene.paint.Color.GREEN);
                txtAmount.clear();
            } else {
                lblMessage.setText("יש להזין סכום חיובי.");
                lblMessage.setTextFill(javafx.scene.paint.Color.RED);
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("נא להזין סכום תקין במספרים.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
        }
    }

    @FXML
    void handleWithdraw(ActionEvent event) {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblMessage.setText("אנא בחר לקוח מהטבלה קודם.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
            return;
        }
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            if (amount > 0 && selected.getBalance() >= amount) {
                // 1. Update the math in the background
                selected.setBalance(selected.getBalance() - amount);
                
                // 2. FORCE JavaFX to redraw the table to show the new number!
                tblCustomers.refresh(); 
                
                lblMessage.setText("נמשכו " + amount + " ש\"ח מיתרה של " + selected.getFirstName());
                lblMessage.setTextFill(javafx.scene.paint.Color.GREEN);
                txtAmount.clear();
            } else {
                lblMessage.setText("יתרה לא מספקת או סכום שגוי.");
                lblMessage.setTextFill(javafx.scene.paint.Color.RED);
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("נא להזין סכום תקין במספרים.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
        }
    }

    @FXML
    void handleShowOrders(ActionEvent event) {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected != null) {
            int orderCount = database.getOrdersByCustomerCode(selected.getCode()).size();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("הזמנות לקוח");
            alert.setHeaderText("הזמנות עבור: " + selected.getFirstName() + " " + selected.getLastName());
            alert.setContentText("ללקוח זה יש " + orderCount + " הזמנות במערכת.");
            alert.showAndWait();
        } else {
            lblMessage.setText("אנא בחר לקוח מהטבלה כדי לראות הזמנות.");
            lblMessage.setTextFill(javafx.scene.paint.Color.RED);
        }
    }

    private void clearFields() {
        txtFirstName.clear();
        txtLastName.clear();
        txtEmail.clear();
        txtPhone.clear();
        txtStreet.clear();
        txtCity.clear();
        txtZipCode.clear();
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