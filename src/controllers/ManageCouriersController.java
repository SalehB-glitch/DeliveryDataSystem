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
import model.Order;
import model.Rider;

public class ManageCouriersController {

    @FXML private TableView<Rider> tblCouriers;
    @FXML private TableColumn<Rider, String> colId;
    @FXML private TableColumn<Rider, String> colFirstName;
    @FXML private TableColumn<Rider, String> colLastName;
    @FXML private TableColumn<Rider, String> colPhone;
    @FXML private TableColumn<Rider, String> colVehicle;
    @FXML private TableColumn<Rider, Boolean> colAvailable;

    // Form fields
    @FXML private TextField txtFirstName;
    @FXML private TextField txtLastName;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<String> cmbVehicle;
    
    // Action fields
    @FXML private TextField txtSearchCode;
    @FXML private TextField txtOrderCodeToUpdate;
    @FXML private ComboBox<String> cmbNewStatus;
    @FXML private TextField txtDeliveredDate;
    
    @FXML private Label lblMessage;

    // IMPORTANT: Using the shared database context!
    private DeliveryDataBase database = DatabaseContext.getInstance(); 
    
    private ObservableList<Rider> courierObservableList;

    @FXML
    public void initialize() {
        // Populate the Vehicle ComboBox directly from your model's static array
        cmbVehicle.getItems().addAll(Rider.VALID_VEHICLES);
        
        // Populate valid statuses for the update order section
        cmbNewStatus.getItems().addAll("pending", "sent", "on_the_way", "delivered");
        txtDeliveredDate.setText("0"); // Default value based on your Order logic

        // Mapping TableColumns to Rider class fields
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        colVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        
        // Custom formatting for the boolean isAvailable property
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));
        colAvailable.setCellFactory(column -> new TableCell<Rider, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item ? "זמין" : "עסוק");
                    setTextFill(item ? javafx.scene.paint.Color.GREEN : javafx.scene.paint.Color.RED);
                }
            }
        });

        refreshTable(database.getRiders());
    }

    private void refreshTable(ArrayList<Rider> ridersToList) {
        courierObservableList = FXCollections.observableArrayList(ridersToList);
        tblCouriers.setItems(courierObservableList);
        tblCouriers.refresh(); 
    }

    @FXML
    void handleAddCourier(ActionEvent event) {
        String fName = txtFirstName.getText();
        String lName = txtLastName.getText();
        String phone = txtPhone.getText();
        String vehicle = cmbVehicle.getValue();

        if (fName.isEmpty() || lName.isEmpty() || phone.isEmpty() || vehicle == null) {
            showMessage("שגיאה: נא למלא את כל השדות.", false);
            return;
        }

        Rider newRider = new Rider(fName, lName, phone, vehicle);
        
        if (database.addRider(newRider)) {
            showMessage("שליח נוסף בהצלחה! קוד: " + newRider.getId(), true);
            refreshTable(database.getRiders());
            clearFields();
        } else {
            showMessage("שגיאה בהוספת שליח למערכת.", false);
        }
    }

    @FXML
    void handleSearchCourier(ActionEvent event) {
        String searchCode = txtSearchCode.getText();
        Rider found = database.findRiderById(searchCode);
        
        if (found != null) {
            showMessage("שליח נמצא: " + found.getFirstName(), true);
            tblCouriers.getSelectionModel().select(found);
            tblCouriers.scrollTo(found);
        } else {
            showMessage("שליח לא נמצא.", false);
        }
    }

    @FXML
    void handleShowOrders(ActionEvent event) {
        Rider selected = tblCouriers.getSelectionModel().getSelectedItem();
        if (selected != null) {
            int count = selected.getAssignedOrders().size();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("הזמנות של שליח");
            alert.setHeaderText("הזמנות עבור: " + selected.getFirstName() + " " + selected.getLastName());
            alert.setContentText("לשליח זה יש " + count + " הזמנות משויכות.");
            alert.showAndWait();
        } else {
            showMessage("אנא בחר שליח מהטבלה קודם.", false);
        }
    }

    @FXML
    void handleUpdateOrderStatus(ActionEvent event) {
        Rider selectedRider = tblCouriers.getSelectionModel().getSelectedItem();
        if (selectedRider == null) {
            showMessage("אנא בחר שליח מהטבלה קודם.", false);
            return;
        }

        String orderCode = txtOrderCodeToUpdate.getText();
        String newStatus = cmbNewStatus.getValue();
        String delDate = txtDeliveredDate.getText();

        if (orderCode.isEmpty() || newStatus == null) {
            showMessage("נא להזין קוד הזמנה ולבחור סטטוס.", false);
            return;
        }

        Order orderToUpdate = database.findOrderByCode(orderCode);
        if (orderToUpdate == null) {
            showMessage("הזמנה לא נמצאה במערכת.", false);
            return;
        }

        // Use your specialized database method to handle the complex logic
        boolean success = database.updateOrderStatusByRider(selectedRider, orderToUpdate, newStatus, delDate);
        
        if (success) {
            showMessage("סטטוס ההזמנה עודכן בהצלחה!", true);
            tblCouriers.refresh(); // Status change might have made the rider available again
            txtOrderCodeToUpdate.clear();
            cmbNewStatus.setValue(null);
        } else {
            showMessage("שגיאה בעדכון. ודא שההזמנה משויכת לשליח זה ושמעבר הסטטוס חוקי.", false);
        }
    }

    @FXML
    void handleShowTopCourier(ActionEvent event) {
        Rider topRider = database.getRiderWithMostDeliveries();
        
        if (topRider != null) {
            ArrayList<Rider> singleList = new ArrayList<>();
            singleList.add(topRider);
            refreshTable(singleList);
            showMessage("מציג את השליח המצטיין במערכת.", true);
        } else {
            showMessage("אין עדיין נתונים על משלוחים.", false);
        }
    }
    
    @FXML
    void handleShowAll(ActionEvent event) {
        refreshTable(database.getRiders());
        showMessage("מציג את כל השליחים.", true);
    }

    private void showMessage(String msg, boolean isSuccess) {
        lblMessage.setText(msg);
        lblMessage.setTextFill(isSuccess ? javafx.scene.paint.Color.GREEN : javafx.scene.paint.Color.RED);
    }

    private void clearFields() {
        txtFirstName.clear();
        txtLastName.clear();
        txtPhone.clear();
        cmbVehicle.setValue(null);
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