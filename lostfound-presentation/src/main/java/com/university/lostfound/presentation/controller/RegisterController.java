
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> roleComboBox;

    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;

    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField visibleConfirmPasswordField;

    @FXML private Label messageLabel;

    @FXML
    public void initialize() {

        roleComboBox.getItems().addAll(
                "Student",
                "Teacher",
                "Staff"
        );

        // Keep visible and hidden password text synchronized.
        visiblePasswordField.textProperty()
                .bindBidirectional(passwordField.textProperty());

        visibleConfirmPasswordField.textProperty()
                .bindBidirectional(confirmPasswordField.textProperty());
    }

    @FXML
    private void togglePasswordVisibility() {

        boolean show = !visiblePasswordField.isVisible();

        visiblePasswordField.setVisible(show);
        visiblePasswordField.setManaged(show);

        passwordField.setVisible(!show);
        passwordField.setManaged(!show);
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {

        boolean show = !visibleConfirmPasswordField.isVisible();

        visibleConfirmPasswordField.setVisible(show);
        visibleConfirmPasswordField.setManaged(show);

        confirmPasswordField.setVisible(!show);
        confirmPasswordField.setManaged(!show);
    }

    @FXML
    private void handleRegister() {

        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        String password = visiblePasswordField.isVisible()
                ? visiblePasswordField.getText()
                : passwordField.getText();

        String confirmPassword = visibleConfirmPasswordField.isVisible()
                ? visibleConfirmPasswordField.getText()
                : confirmPasswordField.getText();

        String selectedRole = roleComboBox.getValue();

        if (fullName.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()
                || selectedRole == null) {

            messageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            messageLabel.setText("Please enter a valid email address.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        // Strong password: minimum 8 characters.
        String passwordPattern =
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

        if (!password.matches(passwordPattern)) {
            messageLabel.setText(
                    "Password must have 8+ characters, uppercase, " +
                    "lowercase, number, and special character."
            );
            return;
        }

        String role = selectedRole.toUpperCase();

        String hashedPassword =
                BCrypt.hashpw(password, BCrypt.gensalt(12));

        String sql = """
                INSERT INTO users
                (full_name, email, password_hash, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, hashedPassword);
            statement.setString(4, role);

            statement.executeUpdate();

            // Return to Login after successful registration.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/login-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) messageLabel.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("University Lost and Found - Login");

        } catch (SQLException e) {

            e.printStackTrace();

            if ("23000".equals(e.getSQLState())) {
                messageLabel.setText(
                        "This email is already registered."
                );
            } else {
                messageLabel.setText(
                        "Registration failed. Check database."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Account created, but could not open Login page."
            );
        }
    }
}
