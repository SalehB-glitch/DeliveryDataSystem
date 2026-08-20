# Food Delivery Management System

This project is a Food Delivery Management System developed as Homework 4 for the Object-Oriented Programming course at the University of Haifa. It builds upon previous assignments by fully converting the system into a Graphical User Interface (GUI) using JavaFX. 

## Core Features

*   **Graphical User Interface:** All operations and business logic interact exclusively through JavaFX windows and forms. The system completely replaces console inputs and utilizes components like `TableView`, `ObservableList`, and `ComboBox`.
*   **Data Persistence:** The system includes save and load functionality using standard text files, utilizing classes like `File`, `FileReader`, and `FileWriter`. Collections are saved into dedicated files such as `customers.txt`, `restaurants.txt`, `orders.txt`, `riders.txt`, and `restAdmins.txt`.
*   **Advanced Data Sorting:** Utilizes Comparable, Comparator, Lambda Expressions, and Method References to sort and filter system data (e.g., sorting orders by final price or couriers by delivery count).
*   **Custom Enums:** Integrates strictly defined enumerations—such as cuisine type, courier vehicle type, order status, or restaurant type—directly into the UI for user selection.

## User Roles and Capabilities

*   **System Administrator:** Serves as the central control hub to manage customers, restaurants, couriers, and restaurant admins. The admin screen provides access to system-wide reports, data sorting, and the execution of data saving and loading.
*   **Customer:** Users can update their personal details, manage a digital wallet (deposit/withdraw), place new orders, view their order history, and browse available or premium restaurants.
*   **Courier:** Delivery personnel can view their assigned and active orders, update specific delivery statuses to "on the way" or "delivered," and review their total delivery history.
*   **Restaurant Admin:** Managers oversee assigned restaurants, add localized customers and orders, assign couriers to deliveries, update restaurant ratings, and toggle the open/closed status of their locations.

## Architectural & Technical Guidelines

*   **Strict OOP Principles:** The system strictly maintains Object-Oriented Programming principles, requiring encapsulation (private/protected modifiers, getters, and setters), polymorphism, and documented methods.
*   **Exception Handling:** Custom exception handling from previous iterations remains intact; errors are displayed via text boxes or console without causing system crashes.
*   **Design Documentation:** The repository is accompanied by a `decisions.pdf` file detailing UI design choices, text file structures, the selected Enums, and the overall save/load architecture.
