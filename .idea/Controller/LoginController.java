/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.util.Duration;
import java.io.IOException;

public class LoginController {

    @FXML
    private void handleLogin(ActionEvent event) {
        try {
            // CHANGED: "Adminpage.fxml" to "client_page.fxml"
            Parent clientRoot = FXMLLoader.load(getClass().getResource("client_page.fxml"));
            
            Scene clientScene = new Scene(clientRoot);
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Set initial opacity for the animation
            clientRoot.setOpacity(0);
            
            window.setScene(clientScene);
            
            // Fade-in animation for the Client Page
            FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), clientRoot);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
            
            window.show();
            
        } catch (IOException e) {
            System.err.println("Error: Could not find client_page.fxml");
            e.printStackTrace();
        }
    }
}