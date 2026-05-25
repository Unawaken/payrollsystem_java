package com.mycompany.mavenproject3;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import java.io.IOException;

public class payslipController {
    
    @FXML
    private Label lblEmployeeId;
    @FXML
    private Label lblStatus;
    @FXML
    private Label lblBasicSalary;
    
    // The 4 total metrics rows
    @FXML
    private Label lblWorkedHours;
    @FXML
    private Label lblAbsentCount;
    @FXML
    private Label lblUndertimeHours;
    @FXML
    private Label lblOvertimeHours;
    
    // Net Pay Display Card
    @FXML
    private Label lblTotalNetPay;

    // Additional Earnings Display
    @FXML
    private Label lblOvertimePay;

    // Deductions List Display Grid
    @FXML
    private Label lblUndertimeDeduction;
    @FXML
    private Label lblLateDeduction;
    @FXML
    private Label lblAbsenceDeduction;
    @FXML
    private Label lblSssDeduction;
    @FXML
    private Label lblPagibigDeduction;
    @FXML
    private Label lblPhilhealthDeduction;
    @FXML
    private Label lblWithholdingTax;
    @FXML
    private Label lblLoansDeduction;

    // 1. A global variable to track whoever is logged in during this session
    private String currentSessionUsername;

    @FXML private Label lblPayslipEmployeeName; // Assuming you have a label for their name

    /**
     * 2. THE PASSTHROUGH METHOD: This receives the username from the client page
     * when the payslip screen opens up!
     * @param loggedInUsername
     */
    public void initData(String loggedInUsername) {
        this.currentSessionUsername = loggedInUsername;
        
        // Dynamic UI Loading: Now you can fetch this specific user's salary info!
        System.out.println("Displaying payslip information for user: " + currentSessionUsername);
        
        // (Optional) You can call your backend text file reader loops here 
        // to populate actual hours, gross pay, deductions, and net pay for this user!
    }
    
    // Inside PayslipPageController.java (or payslipController.java):

    // Global class variable to keep the calculations available across your entire payslip screen
    private GrossPayCalculator periodCalculations;

    /**
     * 💡 THE DATA RECEIVER: Captures the pre-computed payroll math from the client page controller
     * and retains it in memory so we can print it onto the screen labels.
     */
    public void receivePayrollCalculations(GrossPayCalculator calculatedPayroll) {
        this.periodCalculations = calculatedPayroll;

        // Debug logging to verify the data successfully passed the screen switch
        if (this.periodCalculations != null) {
            System.out.println("--- Payroll Data Received on Payslip Screen ---");
            System.out.println("Period Basic Pay: " + this.periodCalculations.getBasicPayForPeriod());
            System.out.println("Computed Net Pay: " + this.periodCalculations.getNetpay());

            // Next, we will run a method right here to take these double numbers 
            // and set them to your FXML Labels (e.g., lblNetPay.setText(String.format("%.2f", periodCalculations.getNetpay())))
            displayCalculatedValuesToLabels();
        }
    }

    /**
     * Takes the pre-calculated numbers from the payroll object 
     * and binds them directly onto our active FXML screen layout labels.
     */
    public void displayCalculatedValuesToLabels() {
        if (this.periodCalculations == null || lblEmployeeId == null) return;

        // 1. Fetch reference models
        Personnel.Employee emp = this.periodCalculations.getDeductionsCalculator().getEmployee(); 
        DeductionsCalculator dc = this.periodCalculations.getDeductionsCalculator();

        // 2. Profile Identity Cards
        lblEmployeeId.setText(emp.getEmployeeId());
        lblStatus.setText(emp.getStatus());
        
        // 3. Timekeeping Attendance Track Counters
        lblWorkedHours.setText(String.format("%.2f hrs", this.periodCalculations.getTotalWorked()));
        lblUndertimeHours.setText(String.format("%.2f hrs", this.periodCalculations.getTotalUndertime()));
        lblOvertimeHours.setText(String.format("%.2f hrs", this.periodCalculations.getTotalOvertime()));
        lblAbsentCount.setText(String.valueOf(this.periodCalculations.getTotalAbsent()) + " days");

        // 4. Financial Currency Values Presentation
        lblBasicSalary.setText(String.format("₱%,.2f", this.periodCalculations.getBasicPayForPeriod()));
        
        // Additional Earnings
        lblOvertimePay.setText(String.format("₱%,.2f", dc.getOvertime()));

        // Deductions Breakdowns
        lblUndertimeDeduction.setText(String.format("₱%,.2f", dc.getUndertime()));
        lblLateDeduction.setText(String.format("₱%,.2f", dc.getLate()));
        lblAbsenceDeduction.setText(String.format("₱%,.2f", dc.getAbsence()));
        lblSssDeduction.setText(String.format("₱%,.2f", dc.getSSS()));
        lblPagibigDeduction.setText(String.format("₱%,.2f", dc.getPagibig()));
        lblPhilhealthDeduction.setText(String.format("₱%,.2f", dc.getPhilhealth()));
        lblWithholdingTax.setText(String.format("₱%,.2f", dc.getWTax()));
        lblLoansDeduction.setText(String.format("₱%,.2f", dc.getLoans()));

        // 5. Grand Total Periodic Net Income
        lblTotalNetPay.setText(String.format("₱%,.2f", this.periodCalculations.getNetpay()));
    }
    /**
     * 3. THE DYNAMIC EXIT HOOK: Passes the current user context back to the dashboard
     */
    @FXML
    private void handleExit(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("client_page.fxml"));
            Parent clientRoot = loader.load();
            
            // Grab the dashboard controller
            clientpagecontroller dashboardController = loader.getController();
            
            // 💡 NO MORE HARDCODING! Pass back the exact username that logged in
            dashboardController.initData(this.currentSessionUsername); 
            
            Scene clientScene = new Scene(clientRoot);
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(clientScene);
            window.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}