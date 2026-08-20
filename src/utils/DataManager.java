package utils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import model.DeliveryDataBase;

public class DataManager {
    
    // The name of the file where your data will be saved
    private static final String FILE_NAME = "delivery_system_data.dat";

    public static boolean saveDatabase(DeliveryDataBase database) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(database);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static DeliveryDataBase loadDatabase() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (DeliveryDataBase) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("No saved data found, or data is corrupted. Starting fresh.");
            return null; // Returns null if there's no save file yet
        }
    }
}