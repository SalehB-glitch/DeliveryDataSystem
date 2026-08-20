package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Customer;
import application.DatabaseContext;

public class ManageBalanceController {

    @FXML private Label lblCurrentBalance;
    @FXML private TextField txtAmount;
    @FXML private Label lblMessage;

    private Customer customer;
    private CustomerDashboardController dashboardController;

    // פונקציה זו מקבלת את הלקוח ואת המסך הראשי כדי שנוכל לדבר איתו
    public void setCustomerData(Customer customer, CustomerDashboardController dashboardController) {
        this.customer = customer;
        this.dashboardController = dashboardController;
        lblCurrentBalance.setText(String.format("יתרה נוכחית: %.2f ₪", customer.getBalance()));
    }

    @FXML
    void handleDeposit(ActionEvent event) {
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            
            if (amount <= 0) {
                lblMessage.setText("הסכום חייב להיות גדול מ-0.");
                return;
            }

            // 1. מעדכנים את היתרה באובייקט הלקוח
            customer.setBalance(customer.getBalance() + amount);

            // 2. שומרים את כל הנתונים לקבצי ה-TXT! (זה יעדכן את customers.txt)
            if (!DatabaseContext.getInstance().saveData()) { lblMessage.setText("השמירה נכשלה."); return; }

            // 3. מרעננים את היתרה במסך הראשי של הלקוח
            if (dashboardController != null) {
                dashboardController.setCustomer(customer); 
            }

            // 4. הודעת הצלחה וסגירת החלון הקטן
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "הופקדו " + amount + " ₪ לחשבונך בהצלחה!");
            alert.setHeaderText(null);
            alert.showAndWait();

            Stage stage = (Stage) txtAmount.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            lblMessage.setText("אנא הכנס מספרים בלבד.");
        }
    }
}