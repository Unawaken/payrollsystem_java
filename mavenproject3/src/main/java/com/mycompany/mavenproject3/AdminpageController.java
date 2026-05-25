package com.mycompany.mavenproject3;
import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ResourceBundle;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import Personnel.*;

public class AdminpageController implements Initializable {

    // FXML IDs must match the fx:id set in your Scene Builder / FXML file
    @FXML
    private TextField txtBasicSalary;
    @FXML
    private TextField txtDailyRate;
    @FXML
    private TextField txtHourlyRate;
    @FXML
    private DatePicker dpBirthday;
    @FXML
    private TextField txtEmployeeId;
    @FXML
    private TextField txtFirstName;  
    @FXML
    private TextField txtLastName;
    @FXML
    private ComboBox<String> statusComboBox;
    @FXML
    private ListView<String> employeeListView;
    @FXML
    private TextField txtLeaves;
    @FXML
    private TextField txtAddress;
    @FXML
    private ComboBox<String> sexComboBox;
    @FXML
    private TextField txtUsername;
    @FXML
    private TextField txtPassword;
    @FXML
    private Button btnEdit;
    
    private ObservableList<String> employeeNames = FXCollections.observableArrayList();
    private boolean isEditMode = false;
    private boolean isNewEmployeeMode = false;
    private ObservableList<String> employeeDisplayList = FXCollections.observableArrayList();


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        statusComboBox.setItems(FXCollections.observableArrayList(
            "Regular", 
            "Probationary", 
            "Contractual", 
            "Part Time"
        ));
        statusComboBox.setValue("Regular");

        // 2. Make rate fields read-only
        txtDailyRate.setEditable(false);
        txtHourlyRate.setEditable(false);
        
        setFieldsEditable(false);

        // Selection Listener for the Sidebar List
        employeeListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // If the user clicks another employee while editing, turn off edit mode first
                if (isEditMode) {
                    cancelEditMode();
                }
                
                isNewEmployeeMode = false;
                
                String[] parts = newValue.split(" - ");
                if (parts.length > 0) {
                    showEmployeeDetails(parts[0].trim());
                }
            }
        });

        // 3. INTEGER VALIDATION for Basic Salary
        // This listener checks every keystroke and reverts if it's not a number
        txtBasicSalary.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                // If the user types a non-digit, reset the text to the previous valid value
                txtBasicSalary.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        
        employeeListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Example newValue: "1001 - Emmanuel De Luna"
                // Extract just the ID portion before the " - "
                String[] parts = newValue.split(" - ");
                if (parts.length > 0) {
                    String selectedId = parts[0].trim();
                    showEmployeeDetails(selectedId);
                }
            }
        });
        
        dpBirthday.setConverter(new javafx.util.StringConverter<LocalDate>() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        @Override public String toString(LocalDate date) {
            return (date != null) ? dtf.format(date) : "";
        }
        @Override public LocalDate fromString(String string) {
            return (string != null && !string.isEmpty()) ? LocalDate.parse(string, dtf) : null;
        }
        });
        
        // Inside your adminpagecontroller.java -> initialize() method:
        statusComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                // Automatically calculate and prompt default leave values when selection modifies
                updateDefaultLeaveField(newVal);
            }
        });
        
        // Inside your adminpagecontroller.java -> initialize() method:

        txtBasicSalary.textProperty().addListener((observable, oldValue, newValue) -> {
            // Every time the user types a character, this block triggers automatically
            if (newValue != null) {
                autoCalculateRates(newValue.trim());
            }
        });
        
        loadEmployeesFromTextFile();
        populateSexComboBox();
        populateStatusComboBox();
    }
    
        /**
     * Automatically prompts the exact default leave credits into the text field 
     * based on the selected employee status variant type.
     */
    private void updateDefaultLeaveField(String employeeType) {
        // Assuming your numeric input field is an FXML TextField named txtLeaveCredits
        if (txtLeaves == null) return;

        double dynamicLeavePrompt = 0.0;

        // Standardize text evaluations to match your dropdown entries safely
        String standardizedType = employeeType.trim().toLowerCase();

        switch (standardizedType) {
            case "regular":
                // Instantiates a temporary subclass to pull default attributes natively
                Personnel.RegularEmployee tempRegular = new Personnel.RegularEmployee("TEMP", "Template", 0.0);
                dynamicLeavePrompt = tempRegular.getLeaveCredits(); // Returns 15.0
                break;

            case "probationary":
                Personnel.ProbationaryEmployee tempProbationary = new Personnel.ProbationaryEmployee("TEMP", "Template", 0.0);
                dynamicLeavePrompt = tempProbationary.getLeaveCredits(); // Returns 5.0
                break;

            case "part-time":
            case "part time":
                // Part-time calculations rely entirely on hourly logs, defaulting leaves to 0
                Personnel.PartTimeEmployee tempPartTime = new Personnel.PartTimeEmployee("TEMP", "Template", 0.0);
                dynamicLeavePrompt = 0.0; 
                break;

            case "contractual":
                // Contractual agreements do not inherit default leaves within the class constructor
                dynamicLeavePrompt = 0.0;
                break;

            default:
                dynamicLeavePrompt = 0.0;
                break;
        }

        // Convert the numeric double property beautifully into your text field output display prompt
        txtLeaves.setText(String.format("%.1f", dynamicLeavePrompt));
    }
    
    @FXML
    private void handleSaveOrAdd(ActionEvent event) {
        String currentId = txtEmployeeId.getText().trim();

        if (currentId.isEmpty()) {
            showAlert("Input Error", "No employee ID active.");
            return;
        }

        // Gather data from form fields
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String sex = sexComboBox.getValue();
        LocalDate bday = dpBirthday.getValue();
        String address = txtAddress.getText().trim();
        String status = statusComboBox.getValue();
        String basicSalary = txtBasicSalary.getText().trim();
        String dailyRate = txtDailyRate.getText().trim();
        String hourlyRate = txtHourlyRate.getText().trim();
        String leaves = txtLeaves.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        // Validation checks
        if (firstName.isEmpty() || lastName.isEmpty() || sex == null || bday == null || status == null || basicSalary.isEmpty()) {
            showAlert("Validation Error", "Please fill in all profile fields.");
            return;
        }
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "Account credentials cannot be empty.");
            return;
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        String formattedBday = dtf.format(bday);

        // Build the comma-separated data strings
        String credLine = currentId + "," + firstName + "," + lastName + "," + sex + "," + 
                          formattedBday + "," + address + "," + status + "," + 
                          basicSalary + "," + dailyRate + "," + hourlyRate + "," + leaves;

        String passLine = username + "," + password;

        boolean success = false;

        if (isNewEmployeeMode) {
            // ---- CASE A: APPEND BRAND NEW RECORD ----
            boolean appendCred = appendToFile("employeecred.txt", credLine);
            boolean appendPass = appendToFile("employeepassword.txt", passLine);
            success = appendCred && appendPass;
            
            // 💡 AUTOMATIC DATABASE GENERATION HOOK
            // We call it here so it only triggers for a BRAND NEW employee registration!
            if (success) {
                createEmployeeTimekeepingFile(username);
            }
            
            isNewEmployeeMode = false; // Reset mode
        } else {
            // ---- CASE B: OVERWRITE EXISTING RECORD ----
            boolean rewriteCred = rewriteFileRecord("employeecred.txt", currentId, credLine, true);
            boolean rewritePass = rewriteFileRecord("employeepassword.txt", currentId, passLine, false);
            success = rewriteCred && rewritePass;
        }

        if (success) {
            showAlert("Success", "Employee records updated successfully!");
            setFieldsEditable(false);
            cancelEditMode();
            loadEmployeesFromTextFile(); // Refresh sidebar list view
        } else {
            showAlert("File Error", "Failed to commit record updates to disk.");
        }
    }
    
    private boolean appendToFile(String fileName, String lineData) {
        try {
            // Step 1: Write to local source directory so it updates in NetBeans instantly
            String sourcePath = "src/main/resources/com/mycompany/mavenproject3/" + fileName;
            File sourceFile = new File(sourcePath);
            if (sourceFile.exists()) {
                try (PrintWriter out = new PrintWriter(new FileWriter(sourceFile, true))) {
                    out.println(lineData);
                }
            }

            // Step 2: Write to active running target resource directory immediately
            URL resourceUrl = getClass().getResource(fileName);
            if (resourceUrl != null) {
                File compiledFile = new File(resourceUrl.toURI());
                try (PrintWriter out = new PrintWriter(new FileWriter(compiledFile, true))) {
                    out.println(lineData);
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @FXML
    private void handleNewEmployeeSetup(ActionEvent event) {
        // Drop any active editing states safely
        cancelEditMode();

        // Set our new tracking state
        isNewEmployeeMode = true;

        // Clear out all fields cleanly
        txtFirstName.clear();
        txtLastName.clear();
        sexComboBox.setValue(null);
        dpBirthday.setValue(null);
        txtAddress.clear();
        statusComboBox.setValue("Active"); // Default to Active for new hires
        txtBasicSalary.clear();
        txtDailyRate.clear();
        txtHourlyRate.clear();
        txtLeaves.setText("0"); // Default to 0 leaves
        txtUsername.clear();
        txtPassword.clear();

        // Auto-generate the next systematic sequential Employee ID
        String nextId = generateNextEmployeeId();
        txtEmployeeId.setText(nextId);

        // Unlock the input fields so the admin can type
        setFieldsEditable(true);
        System.out.println("Form primed for new employee entry: " + nextId);
    }
    
    private String generateNextEmployeeId() {
        String lastId = "2026-000000"; // Fallback starting point

        try (InputStream is = getClass().getResourceAsStream("employeecred.txt")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        String[] tokens = line.split(",");
                        if (tokens.length > 0) {
                            lastId = tokens[0].trim(); // Continually track the last ID seen
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading IDs for sequence generation.");
        }

        try {
            // Split "2026" and "000001"
            String[] parts = lastId.split("-");
            int nextNum = Integer.parseInt(parts[1]) + 1;
            // Format back to 6 digits with leading zeros (e.g., 2026-000007)
            return String.format("%s-%06d", parts[0], nextNum);
        } catch (Exception e) {
            return "2026-000001"; // Ultimate emergency fallback
        }
    }
    /**
 * Universal method to overwrite a row inside your text databases.
 * @param fileName Target text file (employeecred.txt or employeepassword.txt)
 * @param targetId The Employee ID we are hunting down to change
 * @param newLineData The freshly compiled comma-separated data row replacement
 * @param isCredFile True if checking employeecred.txt, false if checking matching rows for passwords
 */
    private boolean rewriteFileRecord(String fileName, String targetId, String newLineData, boolean isCredFile) {
        List<String> fileLines = new ArrayList<>();
        boolean matchFound = false;
        int currentLineCount = 0;

        // Step 1: Read existing contents from your resource stream into memory
        try (InputStream is = getClass().getResourceAsStream(fileName)) {
            if (is == null) {
                System.err.println("Error: Stream source missing for " + fileName);
                return false;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    if (isCredFile) {
                        String[] tokens = line.split(",");
                        if (tokens.length > 0 && tokens[0].trim().equals(targetId)) {
                            fileLines.add(newLineData); // Replace with edited line
                            matchFound = true;
                        } else {
                            fileLines.add(line);
                        }
                    } else {
                        if (currentLineCount == getEmployeeLineIndex(targetId)) {
                            fileLines.add(newLineData); // Replace credential row matching the index
                            matchFound = true;
                        } else {
                            fileLines.add(line);
                        }
                    }
                    currentLineCount++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        // Step 2: Overwrite the active source files on disk permanently
        if (matchFound) {
            try {
                // Find the active running directory path
                URL resourceUrl = getClass().getResource(fileName);
                if (resourceUrl == null) return false;

                File compiledFile = new File(resourceUrl.toURI());

                // Write to the active target running file immediately so the app shows it instantly
                try (PrintWriter writer = new PrintWriter(new FileWriter(compiledFile, false))) {
                    for (String updatedLine : fileLines) {
                        writer.println(updatedLine);
                    }
                }

                // EXTRA STEP: Force-update the source file path inside your project directory
                // This ensures NetBeans text editor displays your edits right away!
                String sourcePath = "src/main/resources/com/mycompany/mavenproject3/" + fileName;
                File sourceFile = new File(sourcePath);
                if (sourceFile.exists()) {
                    try (PrintWriter srcWriter = new PrintWriter(new FileWriter(sourceFile, false))) {
                        for (String updatedLine : fileLines) {
                            srcWriter.println(updatedLine);
                        }
                    }
                }

                return true;
            } catch (Exception e) {
                System.err.println("Failed compiling absolute paths for writing file: " + fileName);
                e.printStackTrace();
            }
        }
        return false;
    }
    
    private int getEmployeeLineIndex(String targetId) {
        int position = 0;
        try (InputStream is = getClass().getResourceAsStream("employeecred.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] tokens = line.split(",");
                if (tokens.length > 0 && tokens[0].trim().equals(targetId)) {
                    return position;
                }
                position++;
            }
        } catch (IOException e) { e.printStackTrace(); }
        return -1;
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    private void setFieldsEditable(boolean editable) {
        // TextFields use setEditable (blocks typing, looks normal)
        txtFirstName.setEditable(editable);
        txtLastName.setEditable(editable);
        txtAddress.setEditable(editable);
        txtBasicSalary.setEditable(editable);
        txtDailyRate.setEditable(editable);
        txtHourlyRate.setEditable(editable);
        txtLeaves.setEditable(editable);
        txtUsername.setEditable(editable);
        txtPassword.setEditable(editable);
        
        // Employee ID should ALWAYS stay read-only so the primary key doesn't break
        txtEmployeeId.setEditable(false); 

        // ComboBox and DatePicker components use setDisable (blocks dropdown selection clicks)
        sexComboBox.setDisable(!editable);
        statusComboBox.setDisable(!editable);
        dpBirthday.setDisable(!editable);
    }
    

    private void populateStatusComboBox() {
        // Populates your status dropdown choices
        statusComboBox.setItems(FXCollections.observableArrayList("Regular", "Probationary", "Contractual", "Part Time"));
        statusComboBox.setPromptText("Select");
    }
    
    private void showEmployeeDetails(String targetId) {
        int targetLineIndex = -1;
        int currentLineCount = 0;
        DateTimeFormatter fileDateFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        try (InputStream is = getClass().getResourceAsStream("employeecred.txt")) {
            if (is == null) return;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    String[] data = line.split(",");
                    if (data.length >= 11) {
                        String id = data[0].trim();
                        if (id.equals(targetId)) {
                            targetLineIndex = currentLineCount;
                            txtEmployeeId.setText(id);
                            txtFirstName.setText(data[1].trim());
                            txtLastName.setText(data[2].trim());
                            sexComboBox.setValue(data[3].trim());
                            try {
                                dpBirthday.setValue(LocalDate.parse(data[4].trim(), fileDateFormat));
                            } catch (DateTimeParseException e) {
                                dpBirthday.setValue(null);
                            }
                            txtAddress.setText(data[5].trim());
                            statusComboBox.setValue(data[6].trim());
                            txtBasicSalary.setText(data[7].trim());
                            txtDailyRate.setText(data[8].trim());
                            txtHourlyRate.setText(data[9].trim());
                            txtLeaves.setText(data[10].trim());
                            break;
                        }
                    }
                    currentLineCount++;
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        if (targetLineIndex != -1) {
            try (InputStream isPass = getClass().getResourceAsStream("employeepassword.txt")) {
                if (isPass == null) return;
                try (BufferedReader passReader = new BufferedReader(new InputStreamReader(isPass))) {
                    String line;
                    int passLineCount = 0;
                    while ((line = passReader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) continue;
                        if (passLineCount == targetLineIndex) {
                            String[] creds = line.split(",");
                            if (creds.length >= 2) {
                                txtUsername.setText(creds[0].trim());
                                txtPassword.setText(creds[1].trim());
                            }
                            break;
                        }
                        passLineCount++;
                    }
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void handleAddEmployee() {
        // 2. Get the date value directly
        LocalDate birthday = dpBirthday.getValue();

        // 3. Simple validation to make sure they actually picked a date
        if (birthday == null) {
            System.err.println("Please select a valid birthday.");
            return;
        }

        // Example: You can extract individual values easily without parsing strings!
        int year = birthday.getYear();
        int month = birthday.getMonthValue();
        int day = birthday.getDayOfMonth();
        
        System.out.println("Selected Birthday: " + birthday.toString()); // Format: YYYY-MM-DD
    }
    
    private void populateSexComboBox() {
        // Create the list of options
        ObservableList<String> options = FXCollections.observableArrayList("Male", "Female");
        
        // Pass the options to the ComboBox component
        sexComboBox.setItems(options);
        
        // Optional: Set a placeholder text so it isn't just blank at the start
        sexComboBox.setPromptText("Select");
    }
    
    private void loadEmployeesFromTextFile() {
        employeeDisplayList.clear();
        try (InputStream is = getClass().getResourceAsStream("employeecred.txt")) {
            if (is == null) return;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    String[] data = line.split(",");
                    if (data.length >= 3) {
                        employeeDisplayList.add(data[0].trim() + " - " + data[1].trim());
                    }
                }
                employeeListView.setItems(employeeDisplayList);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
    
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
    
    @FXML
    private void handleEdit(ActionEvent event) {
        System.out.println("Button was clicked!");
        // Prevent editing if no employee profile is currently chosen
        if (txtEmployeeId.getText().isEmpty()) {
            System.out.println("Select an employee record first before editing!");
            return;
        }

        if (!isEditMode) {
            // ENTERING EDIT MODE
            isEditMode = true;
            setFieldsEditable(true); // Unlock all the inputs
            btnEdit.setText("Save"); // Change button appearance to save action
            btnEdit.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;"); // Optional: Make it green
            System.out.println("Edit mode activated for ID: " + txtEmployeeId.getText());
        } else {
            // SAVING CHANGES
            isEditMode = false;
            setFieldsEditable(false); // Lock the inputs back down
            btnEdit.setText("Edit"); // Revert button look
            btnEdit.setStyle(""); // Reset styling back to default FXML look
            
            saveUpdatedInformation(); // Method where your file writing update script runs
        }
    }
    
    private void cancelEditMode() {
        isEditMode = false;
        setFieldsEditable(false);
        btnEdit.setText("Edit");
        btnEdit.setStyle("");
    }

    private void saveUpdatedInformation() {
        System.out.println("Changes successfully committed for user entry! (We will write the file modification script here next)");
        // TODO: File parsing logic to overwrite the changed values in employeecred.txt and employeepassword.txt
    }
    
    private void autoCalculateRates(String input) {
        // If the field is cleared out, reset the dependent fields dynamically
        if (input.isEmpty()) {
            txtDailyRate.clear();
            txtHourlyRate.clear();
            return;
        }

        try {
            // Convert the current text string to a numeric double
            double basicSalary = Double.parseDouble(input);

            // 💡 Business Rules Calculation Logic:
            // Formula: Daily = Salary / 22 workdays; Hourly = Daily / 8 shifts hours
            double dailyRate = basicSalary / 24.0;
            double hourlyRate = dailyRate / 8.0;

            // Output results straight to your design text fields formatted to 2 decimal places
            txtDailyRate.setText(String.format("%.2f", dailyRate));
            txtHourlyRate.setText(String.format("%.2f", hourlyRate));

        } catch (NumberFormatException e) {
            // Clear outputs silently if the user inputs non-numeric symbols (like symbols or spaces)
            txtDailyRate.clear();
            txtHourlyRate.clear();
        }
    }
    
    @FXML
    private void handleExit(MouseEvent event) { // Labels use MouseEvent
        try {
            Parent clientRoot = FXMLLoader.load(getClass().getResource("login.fxml"));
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
    
    /**
    * Automatically creates a blank timekeeping log file for a newly registered employee
    * inside both the project source files directory and target runtime binaries folder.
    * * @param username The raw username entered during account creation
    * @return true if the file was created successfully or already exists; false on IO failure
    */
   private boolean createEmployeeTimekeepingFile(String username) {
       // Standardize filename to lowercase to maintain strict formatting conventions
       String cleanUsername = username.trim().toLowerCase();
       String filename = cleanUsername + ".txt";

       // Relative path used to locate target build components during live execution
       String relativeFolder = "timekeeping/"; 

       try {
           // 1. PATH A: Create the file in the physical Workspace Source Registry directory
           String srcPathStr = "src/main/resources/com/mycompany/mavenproject3/timekeeping/" + filename;
           File srcFile = new File(srcPathStr);

           // Ensure parent tracking directories are completely formed on disk
           if (srcFile.getParentFile() != null && !srcFile.getParentFile().exists()) {
               srcFile.getParentFile().mkdirs();
           }

           if (!srcFile.exists()) {
               if (srcFile.createNewFile()) {
                   System.out.println("Source log database created successfully: " + srcFile.getAbsolutePath());
               }
           }

           // 2. PATH B: Create the file in the Dynamic Target Production Binary mapping directory
           // This ensures the application can find the file instantly without restarting NetBeans!
           URL resourceFolderUrl = getClass().getResource(relativeFolder);
           if (resourceFolderUrl != null) {
               File targetFolder = new File(resourceFolderUrl.toURI());
               File targetFile = new File(targetFolder, filename);

               if (!targetFile.exists()) {
                   if (targetFile.createNewFile()) {
                       System.out.println("Runtime binary database mirrored: " + targetFile.getAbsolutePath());
                   }
               }
           } else {
               System.err.println("Warning: Runtime 'timekeeping/' folder resource location not ready yet.");
           }

           return true;

       } catch (Exception e) {
           System.err.println("❌ Critical Error: Failed to initialize database file for user: " + cleanUsername);
           e.printStackTrace();
           return false;
       }
   }
    
    
}