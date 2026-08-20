package application; 

import model.DeliveryDataBase;

public class DatabaseContext {
    private static DeliveryDataBase sharedDatabase = new DeliveryDataBase();

    static {
        // This static block runs once when the class is loaded
        sharedDatabase.initializeTestData();
    }
    
    public static DeliveryDataBase getInstance() {
        return sharedDatabase;
    }
    
    public static void setInstance(DeliveryDataBase loadedDatabase) {
        sharedDatabase = loadedDatabase;
    }
}