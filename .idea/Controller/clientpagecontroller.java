package com.mycompany.mavenproject3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import javafx.animation.FadeTransition;
import javafx.util.Duration;


public class clientpagecontroller {

@FXML
private void handleViewPayslip(ActionEvent event) {
    try {
        Parent payslipRoot = FXMLLoader.load(getClass().getResource("payslip_page.fxml"));
        Scene payslipScene = new Scene(payslipRoot);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();

        // 1. Prepare for animation (start invisible)
        payslipRoot.setOpacity(0);
        window.setScene(payslipScene);

        // 2. Create the FadeTransition
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), payslipRoot);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        window.show();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
}