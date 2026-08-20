package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

import model.Customer;
import model.Order;
import application.DatabaseContext;

import java.util.ArrayList;

public class ViewOrdersController {

    @FXML private TableView<Order> tblOrders;
    @FXML private TableColumn<Order, String> colOrderCode;
    @FXML private TableColumn<Order, String> colRestaurant;
    @FXML private TableColumn<Order, String> colStatus;
    @FXML private TableColumn<Order, Double> colPrice;

    private Customer currentCustomer;

    @FXML
    public void initialize() {
        colOrderCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colRestaurant.setCellValueFactory(new PropertyValueFactory<>("restaurantCode"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("finalPrice")); 
    }

    public void setCustomer(Customer customer) {
        this.currentCustomer = customer;
        loadOrders();
    }

    private void loadOrders() {
        if (currentCustomer == null) return;
        
        ArrayList<Order> myOrders = DatabaseContext.getInstance().getOrdersByCustomerCode(currentCustomer.getCode());
        
        ObservableList<Order> observableList = FXCollections.observableArrayList(myOrders);
        tblOrders.setItems(observableList);
    }

    @FXML
    void handleClose(ActionEvent event) {
        Stage stage = (Stage) tblOrders.getScene().getWindow();
        stage.close();
    }
