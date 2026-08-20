package application; 

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/MainPage.fxml"));
            Scene scene = new Scene(root);
          
            primaryStage.setTitle("Food Delivery System");
            primaryStage.setScene(scene);
            primaryStage.show();
            
        } catch(Exception e) {
            System.err.println("Critical Error: Failed to load the main welcome screen.");
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}