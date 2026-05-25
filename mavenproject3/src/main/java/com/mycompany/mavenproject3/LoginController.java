package com.mycompany.mavenproject3;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        // 1. Block empty inputs completely
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Login Error", "Please enter both your Username and Password.");
            return; // Stops code from going further
        }

        // 2. NEW: Check if the user is the Admin first
        if (username.equals("admiiin") && password.equals("password3000")) {
            // Success -> Proceed to the ADMIN page cleanly
            try {
                Parent adminRoot = FXMLLoader.load(getClass().getResource("admin_page.fxml"));
                Scene adminScene = new Scene(adminRoot);
                Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();

                adminRoot.setOpacity(0);
                window.setScene(adminScene);

                FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), adminRoot);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();

                window.show();
                System.out.println("Admin logged in successfully!");

            } catch (IOException e) {
                System.err.println("Error: Could not find admin_page.fxml");
                e.printStackTrace();
            }

        // 3. If it's not the admin, check if it's a valid Employee from the text file
        } else if (isValidCredentials(username, password)) {

            // Success -> Proceed to the CLIENT page cleanly with animation and data transfer
            try {
                // 1. Capture the exact username the employee typed into the login box
                String enteredUsername = txtUsername.getText().trim(); 

                // 2. Load the FXML using the loader instance so we can talk to the controller
                FXMLLoader loader = new FXMLLoader(getClass().getResource("client_page.fxml"));
                Parent clientRoot = loader.load();

                // 3. Grab the client controller instance and pass the username over
                clientpagecontroller controller = loader.getController();
                controller.initData(enteredUsername);

                // 4. Setup the scene and window stage
                Scene clientScene = new Scene(clientRoot);
                Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();

                // 5. Apply your Fade Animation smoothly
                clientRoot.setOpacity(0);
                window.setScene(clientScene);

                FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), clientRoot);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();

                // 6. Show the window
                window.show();
                System.out.println("Employee logged in successfully!");

            } catch (IOException e) {
                System.err.println("Error: Could not find client_page.fxml");
                e.printStackTrace();
            }
        } else {
            // Failure -> Deny entry completely (Neither Admin nor Employee matched)
            showAlert("Login Failed", "Invalid username or password.");
        }
    }
    /**
     * Helper method to read the txt file from resources and look for a match
     */
    private boolean isValidCredentials(String inputUser, String inputPass) {
        System.out.println("Checking text file for Employee: [" + inputUser + "]");

        try (InputStream is = getClass().getResourceAsStream("employeepassword.txt")) {
            if (is == null) {
                System.err.println("CRITICAL ERROR: employeecred.txt not found inside resources!");
                return false;
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue; // Skip blank lines

                    // Flexible Split: Handles spaces or no spaces after the comma
                    String[] credentials = line.split(",");
                    if (credentials.length == 2) {
                        String fileUser = credentials[0].trim();
                        String filePass = credentials[1].trim();

                        System.out.println("Comparing against file entry -> User: [" + fileUser + "] Pass: [" + filePass + "]");

                        // Check for an exact match
                        if (fileUser.equals(inputUser) && filePass.equals(inputPass)) {
                            System.out.println("Match found in text file!");
                            return true; 
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading credential file.");
            e.printStackTrace();
        }

        System.out.println("No matching employee found in text file.");
        return false; 
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}