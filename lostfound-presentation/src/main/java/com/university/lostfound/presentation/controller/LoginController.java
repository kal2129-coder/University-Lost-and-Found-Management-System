
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {

        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter email and password.");
            return;
        }

        String sql = """
                SELECT user_id, full_name, role
                FROM users
                WHERE email = ? AND password_hash = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String fullName = result.getString("full_name");
                    String role = result.getString("role");

                    messageLabel.setText(
                            "Welcome, " + fullName + "! Role: " + role
                    );

                } else {
                    messageLabel.setText("Invalid email or password.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Database error. Check your connection.");
        }
    }
}
