
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private CheckBox showPasswordCheckBox;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    // Show or hide password
    @FXML
    private void initialize() {

        passwordField.textProperty()
                .bindBidirectional(visiblePasswordField.textProperty());

        showPasswordCheckBox.selectedProperty().addListener(
                (observable, oldValue, showPassword) -> {

                    visiblePasswordField.setVisible(showPassword);
                    visiblePasswordField.setManaged(showPassword);

                    passwordField.setVisible(!showPassword);
                    passwordField.setManaged(!showPassword);
                }
        );
    }

    @FXML
    private void handleLogin() {

        String email = emailField.getText().trim();

        // Read password from whichever field is being displayed
        String password = showPasswordCheckBox.isSelected()
                ? visiblePasswordField.getText()
                : passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter email and password.");
            return;
        }

        String sql = """
                SELECT user_id, full_name, role, password_hash
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String hashedPassword =
                            result.getString("password_hash");

                    if (BCrypt.checkpw(password, hashedPassword)) {

                        int userId = result.getInt("user_id");
                        String fullName = result.getString("full_name");
                        String role = result.getString("role");

                        boolean isAdmin =
                                "ADMIN".equalsIgnoreCase(role);

                        String dashboardFile = isAdmin
                                ? "admin-view.fxml"
                                : "dashboard-view.fxml";

                        FXMLLoader loader = new FXMLLoader(
                                getClass().getResource(
                                    "/com/university/lostfound/presentation/"
                                            + dashboardFile
                                )
                        );

                        Parent root = loader.load();

                        if (isAdmin) {

                            AdminController controller =
                                    loader.getController();

                            controller.setAdminUserId(userId);

                        } else {

                            DashboardController controller =
                                    loader.getController();

                            controller.setUserDetails(
                                    userId, fullName, role
                            );
                        }

                        Stage stage =
                                (Stage) emailField.getScene().getWindow();

                        stage.setScene(new Scene(root, 1100, 700));

                        stage.setTitle(isAdmin
                                ? "University Lost and Found - Admin Dashboard"
                                : "University Lost and Found - Dashboard");

                    } else {
                        messageLabel.setText(
                                "Invalid email or password."
                        );
                    }

                } else {
                    messageLabel.setText(
                            "Invalid email or password."
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText(
                    "Login failed. Check the terminal for details."
            );
        }
    }

    @FXML
    private void handleRegister() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                        "/com/university/lostfound/presentation/register-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage =
                    (Stage) emailField.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 650));
            stage.setTitle("User Registration");

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText(
                    "Could not open registration page."
            );
        }
    }
}
