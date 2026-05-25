package com.mycompany.mavenproject3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

public class clientpagecontroller implements Initializable {

    @FXML private Label lblClientName;
    @FXML private ListView<String> monthListView;
    @FXML private TableView<AttendanceRecord> attendanceTable;
    @FXML private TableColumn<AttendanceRecord, String> colDay;
    @FXML private TableColumn<AttendanceRecord, String> colTimeIn;
    @FXML private TableColumn<AttendanceRecord, String> colTimeOut;

    @FXML private RadioButton radioCutoff1;
    @FXML private RadioButton radioCutoff2;
    private ToggleGroup cutoffToggleGroup;

    // Time Input UI components
    @FXML private ComboBox<String> comboHour;
    @FXML private ComboBox<String> comboMinute;
    @FXML private ComboBox<String> comboPeriod;
    @FXML private Button btnAddTimeLog;
    
    // Injecting your FXML Month Add Button
    @FXML private Button btnMonthAdd;

    private String currentActiveUsername;
    private final List<AttendanceRecord> allMasterLogs = new ArrayList<>();
    private final ObservableList<AttendanceRecord> tableDisplayList = FXCollections.observableArrayList();
    private final ObservableList<String> monthDisplayList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // 1. Group the radio buttons so only one can be checked at a time
        cutoffToggleGroup = new ToggleGroup();
        radioCutoff1.setToggleGroup(cutoffToggleGroup);
        radioCutoff2.setToggleGroup(cutoffToggleGroup);
        radioCutoff1.setSelected(true); // Default to Cut-off Period 1 on launch

        // Clear any default items to prevent duplicate rendering bugs
        comboHour.getItems().clear();
        comboMinute.getItems().clear();
        comboPeriod.getItems().clear();

        // 2. POPULATE HOURS DROPDOWN: 01 to 12
        for (int i = 1; i <= 12; i++) {
            comboHour.getItems().add(String.format("%02d", i));
        }

        // 3. POPULATE MINUTES DROPDOWN: 01 to 60 sequentially
        for (int i = 1; i <= 60; i++) {
            comboMinute.getItems().add(String.format("%02d", i));
        }

        // 4. POPULATE PERIOD DROPDOWN: AM and PM
        comboPeriod.getItems().addAll("AM", "PM");

        // Set clean initial selection defaults so they don't show up empty
        comboHour.setValue("07");
        comboMinute.setValue("30");
        comboPeriod.setValue("AM");

        // 5. Setup table column property links
        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));
        colTimeIn.setCellValueFactory(new PropertyValueFactory<>("timeIn"));
        colTimeOut.setCellValueFactory(new PropertyValueFactory<>("timeOut"));
        attendanceTable.setItems(tableDisplayList);

        // Custom table cell renderer to show the numerical Day digits and names directly without slash clipping
        colDay.setCellFactory(column -> new javafx.scene.control.TableCell<AttendanceRecord, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                }
            }
        });

        // Event listeners for month list and cutoff updates
        monthListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        cutoffToggleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));
        colTimeIn.setCellValueFactory(new PropertyValueFactory<>("timeIn"));
        colTimeOut.setCellValueFactory(new PropertyValueFactory<>("timeOut"));

        // 💡 THE READ-ONLY FIX: Disable header sorting clicks completely
        colDay.setSortable(false);
        colTimeIn.setSortable(false);
        colTimeOut.setSortable(false);

        attendanceTable.setItems(tableDisplayList);
        
        // Explicit baseline structural lock enforced on initial application startup
        btnMonthAdd.setDisable(true);
    }

    /**
     * Executes when the user clicks the "Time IN" button.
     */
    @FXML
    private void handleTimeInSubmission(ActionEvent event) {
        String hr = comboHour.getValue();
        String min = comboMinute.getValue();
        String prd = comboPeriod.getValue();

        if (hr == null) hr = "07";
        if (min == null) min = "30";
        if (prd == null) prd = "AM";

        String formattedTimeIn = hr + ":" + min + " " + prd;
        String assignedCutoff = radioCutoff1.isSelected() ? "1" : "2";

        String currentMonthLabel = monthListView.getSelectionModel().getSelectedItem();
        if (currentMonthLabel == null) currentMonthLabel = "May 2026";

        // 1. TIME-OUT GUARDRAIL CHECK (Checks absolute history)
        if (!allMasterLogs.isEmpty()) {
            AttendanceRecord absoluteLastRecord = allMasterLogs.get(allMasterLogs.size() - 1);
            if (absoluteLastRecord.getTimeOut().equals("---")) {
                System.err.println("🛑 ACCESS DENIED: Previous shift on '" + absoluteLastRecord.getDay() + "' needs a Time OUT first!");
                return;
            }
        }

        int nextDayNumber;
        if (!tableDisplayList.isEmpty()) {
            AttendanceRecord lastRecordInView = tableDisplayList.get(tableDisplayList.size() - 1);
            String[] parts = lastRecordInView.getDay().split(" ");
            int lastDayNum = Integer.parseInt(parts[0]);

            // Enforce cutoff limit caps
            if (assignedCutoff.equals("1") && lastDayNum == 13) {
                System.out.println("Cut-off 1 is full! Toggle to Cut-off 2 manually.");
                return;
            }
            if (assignedCutoff.equals("2") && lastDayNum == 27) {
                System.out.println("Cut-off 2 is full! Use the manual Month ADD button.");
                return;
            }

            nextDayNumber = lastDayNum + 1;
            
            // Skip Sundays sequentially along your timeline map layout
            if (nextDayNumber == 7 || nextDayNumber == 14 || nextDayNumber == 21 || nextDayNumber == 28) {
                nextDayNumber++;
            }
        } else {
            nextDayNumber = assignedCutoff.equals("1") ? 1 : 15;
        }

        String nextDayName = getDayOfWeekText(nextDayNumber);
        String finalDayString = nextDayNumber + " " + nextDayName;

        // Compile structural data string row line entry: DayString,TimeIn,TimeOut,Cutoff,MonthLabel
        String rawDataLine = finalDayString + "," + formattedTimeIn + ",---," + assignedCutoff + "," + currentMonthLabel;

        if (appendTimekeepingRecord(currentActiveUsername, rawDataLine)) {
            System.out.println("Logged Time IN: " + finalDayString);
            loadTimekeepingLogs(currentActiveUsername, false);
            checkMonthAddButtonLockStatus();
        }
    }

    /**
     * Executes when the user clicks the "Time Out" button.
     */
    @FXML
    private void handleTimeOutSubmission(ActionEvent event) {
        String hr = comboHour.getValue();
        String min = comboMinute.getValue();
        String prd = comboPeriod.getValue();

        if (hr == null) hr = "05";
        if (min == null) min = "00";
        if (prd == null) prd = "PM";

        String formattedTimeOut = hr + ":" + min + " " + prd;

        if (allMasterLogs.isEmpty()) return;
        AttendanceRecord lastRecord = allMasterLogs.get(allMasterLogs.size() - 1);

        if (!lastRecord.getTimeOut().equals("---")) {
            System.err.println("❌ Error: You have already timed out for this shift!");
            return;
        }

        if (updateLastRecordTimeOut(currentActiveUsername, formattedTimeOut)) {
            System.out.println("Logged Time OUT: " + lastRecord.getDay() + " @ " + formattedTimeOut);
            loadTimekeepingLogs(currentActiveUsername, false);
            checkMonthAddButtonLockStatus(); // Re-evaluate locks instantly when shift completes
        }
    }
    
    @FXML
    private void handleLeaveSubmission(ActionEvent event) {
        // 1. Check what month is highlighted in the sidebar list layout
        String currentMonthLabel = monthListView.getSelectionModel().getSelectedItem();
        if (currentMonthLabel == null) currentMonthLabel = "May 2026";

        // 2. Check what cutoff radio button is active
        String selectedCutoff = "1";
        if (radioCutoff2.isSelected()) {
            selectedCutoff = "2";
        }

        // 3. 🛡️ THE SECURITY GUARD: Count existing entries for this specific cutoff + month
        int existingRecordsCount = 0;
        for (AttendanceRecord record : allMasterLogs) {
            String[] parts = record.getCutoff().split("\\|");
            String recordMonth = (parts.length >= 2) ? parts[1].trim() : "May 2026";

            // Extract the saved cutoff number from the log entry
            String recordCutoff = parts[0].trim(); 

            if (recordMonth.equalsIgnoreCase(currentMonthLabel) && recordCutoff.equals(selectedCutoff)) {
                existingRecordsCount++;
            }
        }

        // Define your absolute cutoff caps (e.g., Cutoff 1 covers max 15 calendar days)
        int maxAllowedDays = (selectedCutoff.equals("1")) ? 15 : 16; 

        // ❌ BLOCK ACTION: If they already reached the maximum days, stop right here!
        if (existingRecordsCount >= maxAllowedDays) {
            System.out.println("⚠️ Guard Triggered: Cutoff " + selectedCutoff + " for " + currentMonthLabel + " is already full (" + existingRecordsCount + " days logged). Actions locked!");

            // Optional: If you want an alert dialog popup box to appear on screen:
            // javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            // alert.setTitle("Cutoff Limit Reached");
            // alert.setHeaderText(null);
            // alert.setContentText("You cannot log any more shifts or leaves for this cutoff period.");
            // alert.showAndWait();

            return; // Exits the method immediately, preventing any text file writes!
        }

        // 4. Find the next sequential day number safely
        int nextDayNumber = 1; 
        for (AttendanceRecord record : allMasterLogs) {
            String[] parts = record.getCutoff().split("\\|");
            String recordMonth = (parts.length >= 2) ? parts[1].trim() : "May 2026";

            if (recordMonth.equals(currentMonthLabel)) {
                String[] dayParts = record.getDay().split(" ");
                try {
                    int existingDay = Integer.parseInt(dayParts[0].trim());
                    if (existingDay >= nextDayNumber) {
                        nextDayNumber = existingDay + 1; 
                    }
                } catch (NumberFormatException e) {
                    // Skip anomaly lines safely
                }
            }
        }

        // 5. Get the current day name string formatting
        String dayOfWeek = java.time.LocalDate.now().getDayOfWeek().toString().toLowerCase();
        String finalDayString = nextDayNumber + " " + dayOfWeek;

        // 6. Create the row text data line using "LEAVE" as the timestamps
        String rawDataLine = finalDayString + ",LEAVE,LEAVE," + selectedCutoff + "," + currentMonthLabel;

        // 7. Save it to the text file and reload the UI screen grid
        if (appendTimekeepingRecord(currentActiveUsername, rawDataLine)) {
            System.out.println("Logged LEAVE for day: " + finalDayString);
            loadTimekeepingLogs(currentActiveUsername, false); 
            checkMonthAddButtonLockStatus();
        } else {
            System.err.println("Failed to write leave record to database.");
        }
    }
    /**
     * Executes when the user clicks your original FXML Month Add Button.
     * Only works when Cut-off 2 is full and completely checked out.
     */
    @FXML
        private void handleManualMonthGeneration(ActionEvent event) {
            String currentMonthLabel = monthListView.getSelectionModel().getSelectedItem();
            if (currentMonthLabel == null) currentMonthLabel = "May 2026";

            // 💡 THE FIX: Changed 'dd MMMM YYYY' to 'dd MMMM yyyy' with lowercase 'yyyy'
            DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");
            LocalDate parsedDate = LocalDate.parse("01 " + currentMonthLabel, DateTimeFormatter.ofPattern("dd MMMM yyyy"));
            LocalDate nextMonthDate = parsedDate.plusMonths(1);
            String targetMonthLabel = nextMonthDate.format(monthFormatter);

            // Generate the first fresh baseline log line row for the new dynamic month calculation
            String rawDataLine = "1 monday," + comboHour.getValue() + ":" + comboMinute.getValue() + " " + comboPeriod.getValue() + ",---,1," + targetMonthLabel;

            if (appendTimekeepingRecord(currentActiveUsername, rawDataLine)) {
                System.out.println("Generated new payroll month cycle: " + targetMonthLabel);

                loadTimekeepingLogs(currentActiveUsername, false);

                // Highlight and switch view tabs cleanly
                if (!monthDisplayList.contains(targetMonthLabel)) {
                    monthDisplayList.add(targetMonthLabel);
                }
                monthListView.getSelectionModel().select(targetMonthLabel);

                radioCutoff1.setSelected(true);
                applyFilters();

                // Lock itself back down instantly for the fresh cycle run
                btnMonthAdd.setDisable(true);
            }
        }

    /**
     * Checks history to verify if Month Add should unlock
     */
    private void checkMonthAddButtonLockStatus() {
        if (!allMasterLogs.isEmpty()) {
            AttendanceRecord lastRecord = allMasterLogs.get(allMasterLogs.size() - 1);
            String[] parts = lastRecord.getDay().split(" ");
            int dayNum = Integer.parseInt(parts[0]);
            
            // Extract core cutoff key token from compound override property mapping
            String cutoff = lastRecord.getCutoff().split("\\|")[0];
            String timeOut = lastRecord.getTimeOut();

            // 💡 UNLOCK CONDITION: Cut-off 2 has reached Day 27 AND its Time OUT has been filled!
            if (cutoff.equals("2") && dayNum == 27 && !timeOut.equals("---")) {
                btnMonthAdd.setDisable(false); // Unlocks the button entirely!
                return;
            }
        }
        btnMonthAdd.setDisable(true); // Maintain protection boundaries
    }

    private String getDayOfWeekText(int num) {
        int check = num % 7;
        if (check == 1) return "monday";
        if (check == 2) return "tuesday";
        if (check == 3) return "wednesday";
        if (check == 4) return "thursday";
        if (check == 5) return "friday";
        return "saturday";
    }

    private void applyFilters() {
        tableDisplayList.clear();
        String selectedMonthLabel = monthListView.getSelectionModel().getSelectedItem();
        if (selectedMonthLabel == null) selectedMonthLabel = "May 2026";
        String targetCutoff = (cutoffToggleGroup.getSelectedToggle() == radioCutoff1) ? "1" : "2";

        for (AttendanceRecord record : allMasterLogs) {
            String[] tokens = record.getCutoff().split("\\|");
            String rCutoff = tokens[0];
            String rMonth = (tokens.length > 1) ? tokens[1] : "May 2026";

            if (rCutoff.equals(targetCutoff) && rMonth.equals(selectedMonthLabel)) {
                tableDisplayList.add(new AttendanceRecord(record.getDay(), record.getTimeIn(), record.getTimeOut(), rCutoff));
            }
        }
    }

    public void initData(String loggedInUsername) {
        this.currentActiveUsername = loggedInUsername;
        loadEmployeeName(loggedInUsername);
        checkMonthAddButtonLockStatus(); // Scan state bounds immediately upon logging in
        loadTimekeepingLogs(loggedInUsername, true); 
        checkMonthAddButtonLockStatus();
    }

    private void loadTimekeepingLogs(String username, boolean isInitialLogin) {
        // Remember current selection if this is a mid-session refresh
        String previouslySelectedMonth = monthListView.getSelectionModel().getSelectedItem();

        allMasterLogs.clear();
        monthDisplayList.clear();
        Set<String> uniqueMonths = new LinkedHashSet<>();
        uniqueMonths.add("May 2026"); // Baseline default

        String logFilePath = "timekeeping/" + username + ".txt";
        String absoluteLastMonthInFile = "May 2026";

        try (InputStream is = getClass().getResourceAsStream(logFilePath)) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        String[] tokens = line.split(",");
                        if (tokens.length >= 4) {
                            String rowMonth = (tokens.length >= 5) ? tokens[4].trim() : "May 2026";
                            uniqueMonths.add(rowMonth);

                            // Keep updating this tracking string so it holds the absolute final row's month
                            absoluteLastMonthInFile = rowMonth;

                            AttendanceRecord record = new AttendanceRecord(tokens[0].trim(), tokens[1].trim(), tokens[2].trim(), tokens[3].trim()) {
                                private final String recordMonth = rowMonth;
                                @Override
                                public String getCutoff() { return super.getCutoff() + "|" + recordMonth; }
                            };
                            allMasterLogs.add(record);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Repopulate the sidebar list channel
        monthDisplayList.addAll(uniqueMonths);
        monthListView.setItems(monthDisplayList);

        // 💡 DETERMINISTIC AUTO-FOCUS POSITIONING
        if (isInitialLogin) {
            // Upon fresh login, jump straight to their most recent active month cycle!
            monthListView.getSelectionModel().select(absoluteLastMonthInFile);
        } else if (previouslySelectedMonth != null && monthDisplayList.contains(previouslySelectedMonth)) {
            // Mid-session update: keep looking at what was already selected
            monthListView.getSelectionModel().select(previouslySelectedMonth);
        } else {
            monthListView.getSelectionModel().selectFirst();
        }

        applyFilters();
    }

    private boolean appendTimekeepingRecord(String username, String lineData) {
        try {
            String srcPath = "src/main/resources/com/mycompany/mavenproject3/timekeeping/" + username + ".txt";
            File srcFile = new File(srcPath);
            if (srcFile.exists()) {
                try (PrintWriter out = new PrintWriter(new FileWriter(srcFile, true))) { out.println(lineData); }
            }
            URL resourceUrl = getClass().getResource("timekeeping/" + username + ".txt");
            if (resourceUrl != null) {
                File targetFile = new File(resourceUrl.toURI());
                try (PrintWriter out = new PrintWriter(new FileWriter(targetFile, true))) { out.println(lineData); }
            }
            return true;
        } catch (Exception e) { 
            return false; 
        }
    }

    private boolean updateLastRecordTimeOut(String username, String cleanTimeOutValue) {
        List<String> fileLinesCache = new ArrayList<>();
        String relativePath = "timekeeping/" + username + ".txt";
        try (InputStream is = getClass().getResourceAsStream(relativePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) fileLinesCache.add(line.trim());
        } catch (Exception e) { 
            return false; 
        }

        if (fileLinesCache.isEmpty()) return false;
        int lastLineIndex = fileLinesCache.size() - 1;
        String[] tokens = fileLinesCache.get(lastLineIndex).split(",");

        if (tokens.length >= 4) {
            String updatedRowLine = tokens[0] + "," + tokens[1] + "," + cleanTimeOutValue + "," + tokens[3];
            if (tokens.length >= 5) updatedRowLine += "," + tokens[4];
            fileLinesCache.set(lastLineIndex, updatedRowLine);
        }

        try {
            String srcPath = "src/main/resources/com/mycompany/mavenproject3/timekeeping/" + username + ".txt";
            File srcFile = new File(srcPath);
            if (srcFile.exists()) {
                try (PrintWriter out = new PrintWriter(new FileWriter(srcFile, false))) {
                    for (String line : fileLinesCache) out.println(line);
                }
            }
            URL resourceUrl = getClass().getResource(relativePath);
            if (resourceUrl != null) {
                File targetFile = new File(resourceUrl.toURI());
                try (PrintWriter out = new PrintWriter(new FileWriter(targetFile, false))) {
                    for (String line : fileLinesCache) out.println(line);
                }
            }
            return true;
        } catch (Exception e) { 
            return false; 
        }
    }

    private void loadEmployeeName(String username) {
        try (InputStream isPass = getClass().getResourceAsStream("employeepassword.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(isPass))) {
            String line; int targetRowIndex = -1; int currentLine = 0;
            while ((line = reader.readLine()) != null) {
                String[] creds = line.split(",");
                if (creds.length > 0 && creds[0].trim().equals(username)) { targetRowIndex = currentLine; break; }
                currentLine++;
            }
            if (targetRowIndex != -1) {
                try (InputStream isCred = getClass().getResourceAsStream("employeecred.txt");
                     BufferedReader reader2 = new BufferedReader(new InputStreamReader(isCred))) {
                    int c = 0;
                    while ((line = reader2.readLine()) != null) {
                        if (c == targetRowIndex) { lblClientName.setText(line.split(",")[1].trim()); break; }
                        c++;
                    }
                }
            }
        } catch (Exception e) {}
    }
    
// Paste this inside clientpagecontroller.java
    public GrossPayCalculator calculateCurrentPeriodTotals(String username, String targetMonth, int targetCutoff) {
        Personnel.Employee currentEmployee = fetchEmployeeProfile(username); 
        if (currentEmployee == null) {
            System.err.println("Error: Employee profile not found for " + username);
            return null;
        }

        ArrayList<DailyRecord> periodRecords = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US);

        String logFilePath = "timekeeping/" + username + ".txt";
        try (java.io.InputStream is = getClass().getResourceAsStream(logFilePath)) {
            if (is != null) {
                try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;

                        String[] tokens = line.split(",");
                        if (tokens.length >= 5) {
                            String fileCutoff = tokens[3].trim();     
                            String fileMonth = tokens[4].trim();      

                            if (fileMonth.equalsIgnoreCase(targetMonth) && fileCutoff.equals(String.valueOf(targetCutoff))) {

                                String[] dayParts = tokens[0].trim().split(" ");
                                int dayNum = Integer.parseInt(dayParts[0]);

                                String rawTimeIn = tokens[1].trim();
                                String rawTimeOut = tokens[2].trim();

                                int militaryTimeIn = 0;
                                int militaryTimeOut = 0;
                                boolean isLeaveDay = false; // Tracks approved leave rows

                                // 💡 LEAVE CHECK: If marked as LEAVE, set our flag!
                                if (rawTimeIn.equalsIgnoreCase("LEAVE") || rawTimeOut.equalsIgnoreCase("LEAVE")) {
                                    militaryTimeIn = -1;  // Uses -1 to differentiate an active leave from an unexcused 0000 absence
                                    militaryTimeOut = -1;
                                    isLeaveDay = true;
                                } else {
                                    if (!rawTimeIn.isEmpty() && !rawTimeIn.equals("0")) {
                                        LocalTime timeInObj = LocalTime.parse(rawTimeIn, timeFormatter);
                                        militaryTimeIn = (timeInObj.getHour() * 100) + timeInObj.getMinute();
                                    }
                                    if (!rawTimeOut.isEmpty() && !rawTimeOut.equals("0")) {
                                        LocalTime timeOutObj = LocalTime.parse(rawTimeOut, timeFormatter);
                                        militaryTimeOut = (timeOutObj.getHour() * 100) + timeOutObj.getMinute();
                                    }
                                }

                                // Create record object
                                DailyRecord dailyRec = new DailyRecord(dayNum, militaryTimeIn, militaryTimeOut);
                                periodRecords.add(dailyRec);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error compiling periodic data calculations.");
            e.printStackTrace();
        }

        GrossPayCalculator calculator = new GrossPayCalculator(currentEmployee);
        calculator.setCutoff(targetCutoff);

        return runPayrollProcessingBridge(calculator, periodRecords, targetCutoff);
    }
    /**
    * Processes the accumulated list items to populate running totals inside the calculator.
    */
   private GrossPayCalculator runPayrollProcessingBridge(GrossPayCalculator calc, ArrayList<DailyRecord> records, int cutoffNum) {
       calc.processpayroll(records);

       // If your Employee class layout doesn't natively preserve getTimeRecords(), 
       // we calculate the running totals explicitly right here using your class logic blueprints
       double totalOvertime = 0;
       double totalUndertime = 0;
       double totalLate = 0;
       int totalAbsent = 0;
       double totalWorked = 0;

       int startDay = (cutoffNum == 1) ? 1 : 16;
       int endDay = (cutoffNum == 1) ? 15 : 31;

       for (DailyRecord record : records) {
           if (record.day >= startDay && record.day <= endDay) {
               totalOvertime += record.getOvertime();
               totalUndertime += record.getUndertime();
               totalLate += record.getLate();
               totalWorked += record.getWorkedHours();

               if (record.isAbsent()) {
                   totalAbsent++;
               }
           }
       }

       // Feed these generated metrics directly into your DeductionsCalculator framework components!
       DeductionsCalculator dc = calc.getDeductionsCalculator();
       dc.calculate_philhealth();
       dc.calculate_overtime(totalOvertime);
       dc.calculate_undertime(totalUndertime);
       dc.calculate_late(totalLate);
       dc.calculate_absence(totalAbsent);
       dc.calculate_SSS();
       dc.calculate_pagibig();
       dc.calculate_W_tax();

       calc.processnetpay(); // Computes the final period values
       return calc;
   }
   
   /**
 * Reads employeecred.txt to look up the target username and instantiates 
 * the exact Personnel Employee subclass with its registered basic salary.
 */
    private Personnel.Employee fetchEmployeeProfile(String targetUsername) {
        String employeeId = "";
        String fullName = "";
        String status = "Regular";
        double basicSalary = 0.0;

        // Step 1: Find the Employee ID linked to this username from your password database
        try (java.io.InputStream isPass = getClass().getResourceAsStream("employeepassword.txt")) {
            if (isPass != null) {
                try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(isPass))) {
                    String line;
                    int lineIndex = 0;
                    int targetIndex = -1;
                    while ((line = reader.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 2 && tokens[0].trim().equalsIgnoreCase(targetUsername)) {
                            targetIndex = lineIndex;
                            break;
                        }
                        lineIndex++;
                    }

                    // Step 2: Use that row index to grab their profile details from employeecred.txt
                    if (targetIndex != -1) {
                        try (java.io.InputStream isCred = getClass().getResourceAsStream("employeecred.txt");
                             java.io.BufferedReader credReader = new java.io.BufferedReader(new java.io.InputStreamReader(isCred))) {
                            String credLine;
                            int currentIdx = 0;
                            while ((credLine = credReader.readLine()) != null) {
                                if (currentIdx == targetIndex) {
                                    String[] data = credLine.split(",");
                                    if (data.length >= 11) {
                                        employeeId = data[0].trim();
                                        fullName = data[1].trim() + " " + data[2].trim();
                                        status = data[6].trim();
                                        basicSalary = Double.parseDouble(data[7].trim());
                                    }
                                    break;
                                }
                                currentIdx++;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error mapping profile info from databases.");
            e.printStackTrace();
        }

        if (employeeId.isEmpty()) return null;

        // Step 3: Instantiate and return the exact specialized OOP Subclass
        switch (status.toLowerCase().trim()) {
            case "regular":
                return new Personnel.RegularEmployee(employeeId, fullName, basicSalary);
            case "probationary":
                return new Personnel.ProbationaryEmployee(employeeId, fullName, basicSalary);
            case "part-time":
            case "part time":
                return new Personnel.PartTimeEmployee(employeeId, fullName, basicSalary);
            case "contractual":
                return new Personnel.ContractualEmployee(employeeId, fullName, basicSalary);
            default:
                return new Personnel.Employee(employeeId, fullName, status, basicSalary);
        }
    }

    @FXML
    private void handleViewPayslip(ActionEvent event) {
        try {
            String currentMonth = monthListView.getSelectionModel().getSelectedItem();
            if (currentMonth == null) currentMonth = "May 2026";

            int selectedCutoff = radioCutoff2.isSelected() ? 2 : 1;

            // 1. RUN THE CALCULATOR ENGINE FOR THIS EMPLOYEE
            GrossPayCalculator finalCalculatedPayroll = calculateCurrentPeriodTotals(currentActiveUsername, currentMonth, selectedCutoff);

            // 2. Switch windows and send this data to your payslipPageController
            FXMLLoader loader = new FXMLLoader(getClass().getResource("payslip_page.fxml"));
            Parent payslipRoot = loader.load();

            // 💡 FIXED: Variable name changed to 'pController' to prevent class-name duplication conflict
            payslipController pController = loader.getController();

            // 3. Hand over the username along with the compiled calculation totals!
            // (If you have an initData method, it stays here. Otherwise, pController handles the calculations)
            try {
                pController.initData(this.currentActiveUsername);
            } catch (Exception e) {
                // Skips silently if initData isn't explicitly implemented yet
            }
            
            // This triggers the label updates on your payslip page instantly!
            pController.receivePayrollCalculations(finalCalculatedPayroll); 

            Scene payslipScene = new Scene(payslipRoot);
            Stage window = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            window.setScene(payslipScene);
            window.show();

        } catch (IOException e) { 
            e.printStackTrace(); 
        }
    }
}