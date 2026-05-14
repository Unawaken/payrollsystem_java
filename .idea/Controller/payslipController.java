/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.mavenproject3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent; // Use MouseEvent for Labels
import java.io.IOException;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

public class payslipController {

    @FXML
    private void handleExit(MouseEvent event) { // Labels use MouseEvent
        try {
            Parent clientRoot = FXMLLoader.load(getClass().getResource("client_page.fxml"));
            Scene clientScene = new Scene(clientRoot);
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // 1. Start invisible
            clientRoot.setOpacity(0);
            window.setScene(clientScene);

            // 2. Animate back to full visibility
            FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), clientRoot);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();

            window.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}