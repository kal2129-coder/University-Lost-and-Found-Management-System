
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.time.LocalDate;

public class LostItemController {

    @FXML private TextField itemNameField;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField locationField;
    @FXML private DatePicker reportDatePicker;
    @FXML private Label messageLabel;

    private int loggedInUserId;
    private String loggedInUserName;
    private String loggedInUserRole;

    // Receive complete user information
    public void setUserDetails(int userId, String fullName, String role) {
        loggedInUserId = userId;
        loggedInUserName = fullName;
        loggedInUserRole = role;
    }

    // Compatible with DashboardController
    public void setLoggedInUserId(int userId) {
        loggedInUserId = userId;
    }

    @FXML
    public void initialize() {
        categoryComboBox.getItems().addAll(
                "Electronics",
                "Books",
                "Clothing",
                "Bags",
                "Documents",
                "Accessories",
                "Other"
        );

        reportDatePicker.setValue(LocalDate.now());
    }

    @FXML
    private void handleSubmit() {

        String name = itemNameField.getText().trim();
        String description = descriptionField.getText().trim();
        String category = categoryComboBox.getValue();
        String location = locationField.getText().trim();
        LocalDate reportDate = reportDatePicker.getValue();

        if (name.isEmpty() || category == null ||
                location.isEmpty() || reportDate == null) {
            messageLabel.setText("Please complete all required fields.");
            return;
        }

        if (loggedInUserId <= 0) {
            messageLabel.setText(
                    "User session not found. Please log in again."
            );
            return;
        }

        String sql = """
                INSERT INTO items
                (item_name, description, category, location,
                 report_date, report_type, status, reported_by)
                VALUES (?, ?, ?, ?, ?, 'LOST', 'LOST', ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, description);
            statement.setString(3, category);
            statement.setString(4, location);
            statement.setDate(5, Date.valueOf(reportDate));
            statement.setInt(6, loggedInUserId);

            statement.executeUpdate();

            messageLabel.setText(
                    "Lost item reported successfully!"
            );

            itemNameField.clear();
            descriptionField.clear();
            categoryComboBox.setValue(null);
            locationField.clear();
            reportDatePicker.setValue(LocalDate.now());

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Failed to report lost item.");
        }
    }

    // Back to Dashboard
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/dashboard-view.fxml"
                    )
            );

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.setUserDetails(
                    loggedInUserId,
                    loggedInUserName,
                    loggedInUserRole
            );

            Stage stage = (Stage) messageLabel.getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("University Lost and Found - Dashboard");

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not return to dashboard.");
        }
    }

    // Logout
    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/login-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) messageLabel.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("University Lost and Found - Login");

            loggedInUserId = 0;
            loggedInUserName = null;
            loggedInUserRole = null;

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not return to login.");
        }
    }
}
