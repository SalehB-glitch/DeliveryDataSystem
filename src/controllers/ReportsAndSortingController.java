package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import application.DatabaseContext;
import model.Customer;
import model.DeliveryDataBase;
import model.Order;
import model.Rider;
import model.SystemReports;
import restaurant.PremiumRestaurant;
import restaurant.Restaurant;
import restaurant.RestaurantRatingComparator;

public class ReportsAndSortingController {

    @FXML private ListView<String> listViewReports;
    @FXML private Label lblReportTitle;
    @FXML private Label lblTotalPayments;

    private DeliveryDataBase database = DatabaseContext.getInstance();

    @FXML
    public void initialize() {
        // Calculate initial total payments to display
        updateTotalPaymentsLabel();
    }

    /**
     * Helper method to convert a list of objects into a list of formatted strings 
     * for the ListView, using the Stream API and Method References.
     */
    private <T> void displayListInView(List<T> list, String title) {
        lblReportTitle.setText(title);
        
        List<String> stringList = list.stream()
                                      .map(Object::toString)
                                      .collect(Collectors.toList());
                                      
        ObservableList<String> observableList = FXCollections.observableArrayList(stringList);
        listViewReports.setItems(observableList);
    }

    // ==========================================
    // SORTING MECHANISMS (Lambdas, Comparators)
    // ==========================================

    @FXML
    void handleSortCustomersByBalance(ActionEvent event) {
        ArrayList<Customer> customers = database.getCustomers();
        Collections.sort(customers); 
        displayListInView(customers, "לקוחות ממוינים לפי יתרת זיכוי (גבוה לנמוך):");
    }

    @FXML
    void handleSortCustomersByName(ActionEvent event) {
        ArrayList<Customer> customers = database.getCustomers();
        // Uses a Lambda Expression
        customers.sort((c1, c2) -> c1.getFirstName().compareToIgnoreCase(c2.getFirstName()));
        displayListInView(customers, "לקוחות ממוינים לפי שם פרטי (א'-ת'):");
    }

    @FXML
    void handleSortRestaurantsByRating(ActionEvent event) {
        ArrayList<Restaurant> restaurants = database.getRestaurants();
        restaurants.sort(new RestaurantRatingComparator());
        displayListInView(restaurants, "מסעדות ממוינות לפי דירוג (גבוה לנמוך):");
    }

    @FXML
    void handleSortOrdersByDate(ActionEvent event) {
        ArrayList<Order> orders = database.getOrders();
        orders.sort((o1, o2) -> o1.getOrderedDate().compareTo(o2.getOrderedDate()));
        displayListInView(orders, "הזמנות ממוינות לפי תאריך הזמנה:");
    }

    @FXML
    void handleSortOrdersByPrice(ActionEvent event) {
        ArrayList<Order> orders = database.getOrders();
        // Uses Method References
        orders.sort(Comparator.comparingDouble(Order::getFinalPrice).reversed());
        displayListInView(orders, "הזמנות ממוינות לפי מחיר סופי (יקר לזול):");
    }

    @FXML
    void handleSortRidersByDeliveries(ActionEvent event) {
        ArrayList<Rider> riders = database.getRiders();
        
        // Complex Lambda: Counts how many "delivered" orders each rider has
        riders.sort((r1, r2) -> {
            long r1Deliveries = r1.getAssignedOrders().stream().filter(Order::isDeliveredStatus).count();
            long r2Deliveries = r2.getAssignedOrders().stream().filter(Order::isDeliveredStatus).count();
            return Long.compare(r2Deliveries, r1Deliveries); // Descending
        });
        
        displayListInView(riders, "שליחים ממוינים לפי כמות משלוחים שהושלמו:");
    }

    // ==========================================
    // FILTERING MECHANISMS (SystemReports class)
    // ==========================================

    @FXML
    void handleShowOpenRestaurants(ActionEvent event) {
        List<Restaurant> openRests = SystemReports.getOpenRestaurants(database.getRestaurants());
        displayListInView(openRests, "כל המסעדות הפתוחות כרגע:");
    }

    @FXML
    void handleShowPremiumRestaurants(ActionEvent event) {
        List<PremiumRestaurant> premiumRests = SystemReports.getPremiumRestaurants(database.getRestaurants());
        displayListInView(premiumRests, "מסעדות יוקרה במערכת:");
    }

    @FXML
    void handleShowAvailableRiders(ActionEvent event) {
        List<Rider> availableRiders = SystemReports.getAvailableRiders(database.getRiders());
        displayListInView(availableRiders, "שליחים זמינים כרגע:");
    }

    @FXML
    void handleShowTotalPayments(ActionEvent event) {
        updateTotalPaymentsLabel();
        lblReportTitle.setText("סך התשלומים חושב ועודכן למטה.");
        listViewReports.setItems(FXCollections.observableArrayList()); // Clear the list view
    }
    
    private void updateTotalPaymentsLabel() {
        double total = SystemReports.getTotalPaid(database.getOrders());
        lblTotalPayments.setText(String.format("%.2f ₪", total));
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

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