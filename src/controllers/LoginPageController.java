package controllers;
import javafx.event.ActionEvent;import javafx.fxml.*;import javafx.scene.*;import javafx.scene.control.*;import javafx.stage.Stage;import application.DatabaseContext;import model.*;import admin.RestAdmin;import java.io.IOException;
public class LoginPageController{
 @FXML private ComboBox<String> cmbRole;@FXML private TextField txtUsername;@FXML private PasswordField txtPassword;@FXML private Label lblError;
 @FXML public void initialize(){cmbRole.getItems().setAll("מנהל מערכת","מנהל מסעדה","שליח","לקוח");}
 @FXML void handleRoleChange(ActionEvent e){txtPassword.setDisable(false);if("לקוח".equals(cmbRole.getValue()))txtPassword.setPromptText("טלפון (אופציונלי)");else if("שליח".equals(cmbRole.getValue()))txtPassword.setPromptText("מספר טלפון");else txtPassword.setPromptText("סיסמה");}
 @FXML void handleLogin(ActionEvent e){String role=cmbRole.getValue(),u=txtUsername.getText().trim(),p=txtPassword.getText();if(role==null||u.isEmpty()){error("נא לבחור תפקיד ולהזין שם משתמש/קוד");return;}DeliveryDataBase db=DatabaseContext.getInstance();try{
   if("מנהל מערכת".equals(role)){if(!db.getSystemAdministrator().getUsername().equals(u)||!db.getSystemAdministrator().getPassword().equals(p)){error("פרטי מנהל מערכת שגויים");return;}go(e,"/views/AdminDashboard.fxml","מנהל מערכת",null);}
   else if("מנהל מסעדה".equals(role)){RestAdmin a=db.findRestAdminByCredentials(u,p);if(a==null){error("שם משתמש או סיסמה שגויים");return;}go(e,"/views/RestAdminDashboard.fxml","מנהל מסעדה",a);}
   else if("שליח".equals(role)){Rider x=db.findRiderByCredentials(u,p);if(x==null){error("קוד שליח או טלפון שגויים");return;}go(e,"/views/RiderDashboard.fxml","מסך שליח",x);}
   else {Customer c=db.findCustomerByCredentials(u,p);if(c==null){error("קוד לקוח או טלפון שגויים");return;}go(e,"/views/CustomerDashboard.fxml","מסך לקוח",c);}
 }catch(Exception ex){error("שגיאה בטעינת המסך: "+ex.getMessage());}}
 private void go(ActionEvent e,String path,String title,Object data)throws IOException{FXMLLoader l=new FXMLLoader(getClass().getResource(path));Parent root=l.load();Object c=l.getController();if(c instanceof CustomerDashboardController)((CustomerDashboardController)c).setCustomer((Customer)data);else if(c instanceof RiderDashboardController)((RiderDashboardController)c).setRider((Rider)data);else if(c instanceof RestAdminDashboardController)((RestAdminDashboardController)c).setAdmin((RestAdmin)data);Stage s=(Stage)((Node)e.getSource()).getScene().getWindow();s.setTitle(title);s.setScene(new Scene(root));s.show();}
 private void error(String s){lblError.setText(s);}
 @FXML void handleBack(ActionEvent e){try{Parent root=FXMLLoader.load(getClass().getResource("/views/MainPage.fxml"));Stage s=(Stage)((Node)e.getSource()).getScene().getWindow();s.setScene(new Scene(root));}catch(IOException ex){error("שגיאה");}}
}
