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
import model.Customer;
import model.Order;
import restaurant.Restaurant;

public class ManageOrdersController {

    @FXML private TableView<Order> tblOrders;
    @FXML private TableColumn<Order, String> colCode;
    @FXML private TableColumn<Order, String> colCustomerCode;
    @FXML private TableColumn<Order, String> colRestaurantCode;
    @FXML private TableColumn<Order, String> colRiderCode;
    @FXML private TableColumn<Order, String> colOrderedDate;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colBasicPrice;
    @FXML private TableColumn<Order, Double> colFinalPrice;

    // Form fields
    @FXML private TextField txtCustomerCode;
    @FXML private TextField txtRestaurantCode;
    @FXML private TextField txtOrderedDate;
    @FXML private TextField txtBasicPrice;
    
    // Action fields
    @FXML private TextField txtSearchFilter;
    @FXML private Label lblMessage;

    // TODO: Connect this to your single shared DeliveryDataBase instance
    private DeliveryDataBase database = DatabaseContext.getInstance();
    
    private ObservableList<Order> orderObservableList;

    @FXML
    public void initialize() {
        // Mapping TableColumns to Order class fields
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colCustomerCode.setCellValueFactory(new PropertyValueFactory<>("customerCode"));
        colRestaurantCode.setCellValueFactory(new PropertyValueFactory<>("restaurantCode"));
        colRiderCode.setCellValueFactory(new PropertyValueFactory<>("riderCode"));
        colOrderedDate.setCellValueFactory(new PropertyValueFactory<>("orderedDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colBasicPrice.setCellValueFactory(new PropertyValueFactory<>("basicPrice"));
        colFinalPrice.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));

        // Format rider code column to show "Not assigned" if null (matching your toString logic)
        colRiderCode.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null || item.isEmpty()) {
                    setText("Not assigned");
                    setTextFill(javafx.scene.paint.Color.GRAY);
                } else {
                    setText(item);
                    setTextFill(javafx.scene.paint.Color.BLACK);
                }
            }
        });

        refreshTable(database.getOrders());
    }

    private void refreshTable(ArrayList<Order> ordersToList) {
        orderObservableList = FXCollections.observableArrayList(ordersToList);
        tblOrders.setItems(orderObservableList);
        tblOrders.refresh();
    }

    @FXML
    void handleAddOrder(ActionEvent event) {
        try {
            String custCode = txtCustomerCode.getText();
            String restCode = txtRestaurantCode.getText();
            String date = txtOrderedDate.getText();
            double price = Double.parseDouble(txtBasicPrice.getText());

            // 1. Validate Customer exists
            Customer customer = database.findCustomerByCode(custCode);
            if (customer == null) {
                showMessage("שגיאה: לקוח לא נמצא במערכת.", false);
                return;
            }

            // 2. Validate Restaurant exists
            Restaurant restaurant = database.findRestaurantByCode(restCode);
            if (restaurant == null) {
                showMessage("שגיאה: מסעדה לא נמצאה במערכת.", false);
                return;
            }

            // 3. Create the order 
            Order newOrder = new Order(custCode, restaurant, date, price);

            // 4. Try to add to DB (Checks balance internally)
            if (database.addOrder(newOrder)) {
                showMessage("הזמנה נוספה בהצלחה! קוד: " + newOrder.getCode(), true);
                refreshTable(database.getOrders());
                clearFields();
            } else {
                showMessage("שגיאה בהוספת הזמנה (ייתכן שאין ללקוח מספיק יתרה).", false);
            }
        } catch (NumberFormatException e) {
            showMessage("שגיאה: מחיר בסיס חייב להיות מספר תקין.", false);
        }
    }

    @FXML
    void handleSearchOrder(ActionEvent event) {
        String searchCode = txtSearchFilter.getText();
        Order found = database.findOrderByCode(searchCode);
        
        if (found != null) {
            showMessage("הזמנה נמצאה.", true);
            tblOrders.getSelectionModel().select(found);
            tblOrders.scrollTo(found);
        } else {
            showMessage("הזמנה לא נמצאה.", false);
        }
    }

    @FXML
    void handleFilterByCustomer(ActionEvent event) {
        String custCode = txtSearchFilter.getText();
        ArrayList<Order> filteredOrders = database.getOrdersByCustomerCode(custCode);
        refreshTable(filteredOrders);
        showMessage("מציג הזמנות עבור לקוח: " + custCode, true);
    }

    @FXML
    void handleFilterByRestaurant(ActionEvent event) {
        String restCode = txtSearchFilter.getText();
        ArrayList<Order> filteredOrders = new ArrayList<>();
        
        for (Order order : database.getOrders()) {
            if (order.getRestaurantCode().equals(restCode)) {
                filteredOrders.add(order);
            }
        }
        
        refreshTable(filteredOrders);
        showMessage("מציג הזמנות עבור מסעדה: " + restCode, true);
    }

    @FXML
    void handleShowHighestPrice(ActionEvent event) {
        Order maxOrder = null;
        double maxPrice = -1;

        for (Order order : database.getOrders()) {
            if (order.getFinalPrice() > maxPrice) {
                maxPrice = order.getFinalPrice();
                maxOrder = order;
            }
        }

        if (maxOrder != null) {
            ArrayList<Order> singleItemList = new ArrayList<>();
            singleItemList.add(maxOrder);
            refreshTable(singleItemList);
            showMessage("מציג את ההזמנה היקרה ביותר במערכת.", true);
        } else {
            showMessage("אין הזמנות במערכת.", false);
        }
    }

    @FXML
    void handleShowAll(ActionEvent event) {
        refreshTable(database.getOrders());
        showMessage("מציג את כל ההזמנות.", true);
        txtSearchFilter.clear();
    }

    private void showMessage(String msg, boolean isSuccess) {
        lblMessage.setText(msg);
        lblMessage.setTextFill(isSuccess ? javafx.scene.paint.Color.GREEN : javafx.scene.paint.Color.RED);
    }

    private void clearFields() {
        txtCustomerCode.clear();
        txtRestaurantCode.clear();
        txtOrderedDate.clear();
        txtBasicPrice.clear();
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