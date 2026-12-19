package com.university.lostfound.presentation.controller;

import com.university.lostfound.application.service.ClaimItemUseCase;
import com.university.lostfound.domain.model.Claim;
import com.university.lostfound.infrastructure.database.DatabaseConnection;
import com.university.lostfound.infrastructure.repository.MySQLClaimRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ClaimController {

    @FXML
    private ComboBox<ItemOption> itemComboBox;

    @FXML
    private TextArea descriptionField;

    @FXML
    private TextArea proofOfOwnershipField;

    @FXML
    private Label messageLabel;

    private int loggedInUserId;
    private String loggedInUserName;
    private String loggedInUserRole;

    private final ClaimItemUseCase claimItemUseCase =
            new ClaimItemUseCase(new MySQLClaimRepository());

    public void setLoggedInUserId(int userId) {
        this.loggedInUserId = userId;
        loadFoundItems();
    }

    public void setUserDetails(
            int userId,
            String fullName,
            String role) {

        this.loggedInUserId = userId;
        this.loggedInUserName = fullName;
        this.loggedInUserRole = role;

        loadFoundItems();
    }

    @FXML
    public void initialize() {
        itemComboBox.setItems(
                FXCollections.observableArrayList()
        );
    }

    // Load available found items.
    private void loadFoundItems() {

        itemComboBox.getItems().clear();

        String sql = """
                SELECT item_id, item_name, category, location
                FROM items
                WHERE report_type = 'FOUND'
                  AND status = 'FOUND'
                  AND reported_by <> ?
                ORDER BY created_at DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, loggedInUserId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    ItemOption item = new ItemOption(
                            result.getInt("item_id"),
                            result.getString("item_name"),
                            result.getString("category"),
                            result.getString("location")
                    );

                    itemComboBox.getItems().add(item);
                }
            }

            if (itemComboBox.getItems().isEmpty()) {
                messageLabel.setText(
                        "No available found items to claim."
                );
            } else {
                messageLabel.setText(
                        itemComboBox.getItems().size()
                                + " found item(s) available."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Could not load found items."
            );
        }
    }

    // Submit a claim through the Application use case.
    @FXML
    private void handleSubmit() {

        if (loggedInUserId <= 0) {
            messageLabel.setText(
                    "Please log in again."
            );
            return;
        }

        ItemOption selectedItem = itemComboBox.getValue();

        String description = descriptionField.getText() == null
                ? ""
                : descriptionField.getText().trim();

        String proof = proofOfOwnershipField.getText() == null
                ? ""
                : proofOfOwnershipField.getText().trim();

        if (selectedItem == null) {
            messageLabel.setText(
                    "Please select the found item."
            );
            return;
        }

        if (description.length() < 10) {
            messageLabel.setText(
                    "Claim description must contain at least 10 characters."
            );
            return;
        }

        if (proof.length() < 10) {
            messageLabel.setText(
                    "Proof of ownership must contain at least 10 characters."
            );
            return;
        }

        try {

            Claim claim = new Claim(
                    selectedItem.getItemId(),
                    loggedInUserId,
                    description,
                    proof
            );

            boolean saved = claimItemUseCase.execute(claim);

            if (saved) {

                messageLabel.setText(
                        "Claim submitted successfully! Status: PENDING."
                );

                descriptionField.clear();
                proofOfOwnershipField.clear();
                itemComboBox.setValue(null);

                loadFoundItems();

            } else {

                messageLabel.setText(
                        "Claim not submitted. The item may be unavailable "
                                + "or you already have a pending claim."
                );
            }

        } catch (IllegalArgumentException e) {

            messageLabel.setText(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Failed to submit claim. Please try again."
            );
        }
    }

    // Return to the dashboard.
    @FXML
    private void handleBack() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/dashboard-view.fxml"
                    )
            );

            Parent root = loader.load();

            DashboardController controller =
                    loader.getController();

            controller.setUserDetails(
                    loggedInUserId,
                    loggedInUserName,
                    loggedInUserRole
            );

            Stage stage = (Stage)
                    itemComboBox.getScene().getWindow();

            stage.setScene(
                    new Scene(root, 1000, 700)
            );

            stage.setTitle(
                    "University Lost and Found Dashboard"
            );

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Could not return to dashboard."
            );
        }
    }

    // Representation of an item in the ComboBox.
    public static class ItemOption {

        private final int itemId;
        private final String itemName;
        private final String category;
        private final String location;

        public ItemOption(
                int itemId,
                String itemName,
                String category,
                String location) {

            this.itemId = itemId;
            this.itemName = itemName;
            this.category = category;
            this.location = location;
        }

        public int getItemId() {
            return itemId;
        }

        @Override
        public String toString() {
            return itemName
                    + " - " + category
                    + " (" + location + ")";
        }
    }
}