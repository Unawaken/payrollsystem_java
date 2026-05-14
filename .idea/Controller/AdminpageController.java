package com.mycompany.mavenproject3;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class AdminpageController implements Initializable {

    // FXML IDs must match the fx:id set in your Scene Builder / FXML file
    @FXML
    private TextField txtBasicSalary;
    @FXML
    private TextField txtDailyRate;
    @FXML
    private TextField txtHourlyRate;
    @FXML
    private ComboBox<String> statusComboBox;

    /**
     * Initializes the controller class. This runs automatically when the FXML loads.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // 1. Populate the ComboBox with the modern dropdown style
        statusComboBox.setItems(FXCollections.observableArrayList(
            "Regular", 
            "Probationary", 
            "Contractual", 
            "Part Time"
        ));
        
        // 2. Set a default selection
        statusComboBox.setValue("Regular");

        // 3. Make rate fields read-only so users can't manually break the math
        txtDailyRate.setEditable(false);
        txtHourlyRate.setEditable(false);
    }

    /**
     * This method is linked to the "Submit" button's onAction in FXML
     */
    @FXML
    private void handleCalculate(ActionEvent event) {
        try {
            // Get the raw input string
            String input = txtBasicSalary.getText().trim();

            if (input.isEmpty()) {
                showError("Input Error", "Basic Salary field cannot be empty.");
                return;
            }

            // Convert input to double
            double basicSalary = Double.parseDouble(input);

            // Calculation Logic
            // Formula: Daily = Salary / 22 days; Hourly = Daily / 8 hours
            double dailyRate = basicSalary / 22;
            double hourlyRate = dailyRate / 8;

            // Output to text fields formatted to 2 decimal places
            txtDailyRate.setText(String.format("%.2f", dailyRate));
            txtHourlyRate.setText(String.format("%.2f", hourlyRate));

        } catch (NumberFormatException e) {
            // If the user types letters or symbols like "," or "PHP"
            showError("Invalid Number", "Please enter a valid numeric amount (e.g., 20000).");
            txtDailyRate.clear();
            txtHourlyRate.clear();
        }
    }

    // Helper method to show quick error popups
private void showError(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}