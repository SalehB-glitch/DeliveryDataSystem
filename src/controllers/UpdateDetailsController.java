package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Customer;
import application.DatabaseContext;

public class UpdateDetailsController {

    @FXML private TextField txtFirstName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtLastName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtCity;
    @FXML private TextField txtStreet;
    @FXML private Label lblMessage;

    private Customer customer;
    private CustomerDashboardController dashboardController;

    // הפונקציה הזו מכניסה את הנתונים הקיימים לתוך השדות כשהמסך נפתח
    public void setCustomerData(Customer customer, CustomerDashboardController dashboardController) {
        this.customer = customer;
        this.dashboardController = dashboardController;

        txtFirstName.setText(customer.getFirstName());
        txtLastName.setText(customer.getLastName());
        txtEmail.setText(customer.getEmail());
        txtPhone.setText(customer.getPhoneNumber());
        txtCity.setText(customer.getCity());
        txtStreet.setText(customer.getStreet());
    }

    @FXML
    void handleSave(ActionEvent event) {
        if (txtFirstName.getText().isEmpty() || txtLastName.getText().isEmpty()) {
            lblMessage.setText("שם פרטי ושם משפחה הם שדות חובה.");
            return;
        }

        // 1. מעדכנים את האובייקט
        customer.setFirstName(txtFirstName.getText());
        customer.setLastName(txtLastName.getText());
        customer.setEmail(txtEmail.getText());
        customer.setPhoneNumber(txtPhone.getText());
        customer.setCity(txtCity.getText());
        customer.setStreet(txtStreet.getText());

        // 2. שומרים לקבצי ה-TXT
        if (!DatabaseContext.getInstance().saveData()) {
            lblMessage.setText("השמירה נכשלה. לא הוצגה הודעת הצלחה.");
            return;
        }

        // 3. מרעננים את המסך הראשי (כדי שהשם החדש יופיע)
        if (dashboardController != null) {
            dashboardController.setCustomer(customer);
        }

        // 4. הודעה וסגירה
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "הפרטים עודכנו בהצלחה ונשמרו במערכת!");
        alert.setHeaderText(null);
        alert.showAndWait();

        Stage stage = (Stage) txtFirstName.getScene().getWindow();
        stage.close();
    }
}