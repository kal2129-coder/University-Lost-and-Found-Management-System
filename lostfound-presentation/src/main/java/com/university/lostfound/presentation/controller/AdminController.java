package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class AdminController {

    private int adminUserId;

    // Admin registration fields
    @FXML private TextField adminNameField;
    @FXML private TextField adminEmailField;
    @FXML private PasswordField adminPasswordField;
    @FXML private TextField visibleAdminPasswordField;
    @FXML private PasswordField confirmAdminPasswordField;
    @FXML private TextField visibleConfirmAdminPasswordField;

    // Claims table
    @FXML private TableView<ClaimRow> claimsTable;
    @FXML private TableColumn<ClaimRow, Integer> claimIdColumn;
    @FXML private TableColumn<ClaimRow, Integer> claimItemIdColumn;
    @FXML private TableColumn<ClaimRow, String> claimItemColumn;
    @FXML private TableColumn<ClaimRow, String> claimantColumn;
    @FXML private TableColumn<ClaimRow, String> emailColumn;
    @FXML private TableColumn<ClaimRow, String> descriptionColumn;
    @FXML private TableColumn<ClaimRow, String> proofOfOwnershipColumn;
    @FXML private TableColumn<ClaimRow, String> claimStatusColumn;
    @FXML private TableColumn<ClaimRow, Timestamp> claimDateColumn;

    // Items table
    @FXML private TableView<ItemRow> itemsTable;
    @FXML private TableColumn<ItemRow, Integer> itemIdColumn;
    @FXML private TableColumn<ItemRow, String> itemNameColumn;
    @FXML private TableColumn<ItemRow, String> itemTypeColumn;
    @FXML private TableColumn<ItemRow, String> itemCategoryColumn;
    @FXML private TableColumn<ItemRow, String> itemLocationColumn;
    @FXML private TableColumn<ItemRow, String> itemStatusColumn;
    @FXML private TableColumn<ItemRow, String> reporterColumn;

    @FXML private Label messageLabel;

    private final ObservableList<ClaimRow> claimList =
            FXCollections.observableArrayList();

    private final ObservableList<ItemRow> itemList =
            FXCollections.observableArrayList();

    public void setAdminUserId(int adminUserId) {
        this.adminUserId = adminUserId;
    }

    @FXML
    public void initialize() {
        configureTables();
        loadClaims();
        loadItems();
    }

    // SHOW / HIDE ADMIN PASSWORD
    @FXML
    public void toggleAdminPasswordVisibility() {

        boolean show = !visibleAdminPasswordField.isVisible();

        if (show) {
            visibleAdminPasswordField.setText(adminPasswordField.getText());
        } else {
            adminPasswordField.setText(visibleAdminPasswordField.getText());
        }

        visibleAdminPasswordField.setVisible(show);
        visibleAdminPasswordField.setManaged(show);

        adminPasswordField.setVisible(!show);
        adminPasswordField.setManaged(!show);
    }

    // SHOW / HIDE CONFIRM PASSWORD
    @FXML
    public void toggleConfirmAdminPasswordVisibility() {

        boolean show = !visibleConfirmAdminPasswordField.isVisible();

        if (show) {
            visibleConfirmAdminPasswordField.setText(
                    confirmAdminPasswordField.getText());
        } else {
            confirmAdminPasswordField.setText(
                    visibleConfirmAdminPasswordField.getText());
        }

        visibleConfirmAdminPasswordField.setVisible(show);
        visibleConfirmAdminPasswordField.setManaged(show);

        confirmAdminPasswordField.setVisible(!show);
        confirmAdminPasswordField.setManaged(!show);
    }

    private String getAdminPassword() {
        return visibleAdminPasswordField.isVisible()
                ? visibleAdminPasswordField.getText()
                : adminPasswordField.getText();
    }

    private String getConfirmAdminPassword() {
        return visibleConfirmAdminPasswordField.isVisible()
                ? visibleConfirmAdminPasswordField.getText()
                : confirmAdminPasswordField.getText();
    }

    // CONFIGURE TABLE COLUMNS
    private void configureTables() {

        claimIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("claimId"));
        claimItemIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemId"));
        claimItemColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemName"));
        claimantColumn.setCellValueFactory(
                new PropertyValueFactory<>("claimant"));
        emailColumn.setCellValueFactory(
                new PropertyValueFactory<>("email"));
        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        if (proofOfOwnershipColumn != null) {
            proofOfOwnershipColumn.setCellValueFactory(
                    new PropertyValueFactory<>("proofOfOwnership"));
        }

        claimStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));
        claimDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("claimDate"));

        itemIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemId"));
        itemNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemName"));
        itemTypeColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemType"));
        itemCategoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category"));
        itemLocationColumn.setCellValueFactory(
                new PropertyValueFactory<>("location"));
        itemStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));
        reporterColumn.setCellValueFactory(
                new PropertyValueFactory<>("reporter"));
    }

    // LOAD CLAIMS - OLDEST CLAIM ID FIRST
    @FXML
    public void loadClaims() {

        claimList.clear();

        String sql = """
                SELECT c.claim_id,
                       c.item_id,
                       i.item_name,
                       u.full_name,
                       u.email,
                       c.claim_description,
                       c.proof_of_ownership,
                       c.status,
                       c.created_at
                FROM claims c
                JOIN items i ON c.item_id = i.item_id
                JOIN users u ON c.user_id = u.user_id
                ORDER BY c.claim_id ASC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                claimList.add(new ClaimRow(
                        rs.getInt("claim_id"),
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("claim_description"),
                        rs.getString("proof_of_ownership"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at")
                ));
            }

            claimsTable.setItems(claimList);

        } catch (SQLException e) {
            showMessage("Could not load claims: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // LOAD ITEMS - SMALLEST ITEM ID FIRST
    @FXML
    public void loadItems() {

        itemList.clear();

        String sql = """
                SELECT i.item_id,
                       i.item_name,
                       i.report_type,
                       i.category,
                       i.location,
                       i.status,
                       u.full_name
                FROM items i
                JOIN users u ON i.reported_by = u.user_id
                ORDER BY i.item_id ASC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                itemList.add(new ItemRow(
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("report_type"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getString("full_name")
                ));
            }

            itemsTable.setItems(itemList);

        } catch (SQLException e) {
            showMessage("Could not load items: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // VIEW FULL PROOF OF OWNERSHIP
    @FXML
    public void handleViewProof() {

        ClaimRow selectedClaim =
                claimsTable.getSelectionModel().getSelectedItem();

        if (selectedClaim == null) {
            showMessage("Please select a claim first.");
            return;
        }

        String proof = selectedClaim.getProofOfOwnership();

        if (proof == null || proof.isBlank()) {
            showMessage(
                    "No proof of ownership was submitted for this claim."
            );
            return;
        }

        TextArea proofArea = new TextArea(proof);
        proofArea.setEditable(false);
        proofArea.setWrapText(true);
        proofArea.setPrefColumnCount(50);
        proofArea.setPrefRowCount(12);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Proof of Ownership");
        alert.setHeaderText(
                "Ownership Evidence - Claim #" + selectedClaim.getClaimId()
        );

        alert.setContentText(
                "Item: " + selectedClaim.getItemName()
                + "\nClaimant: " + selectedClaim.getClaimant()
        );

        alert.getDialogPane().setExpandableContent(proofArea);
        alert.getDialogPane().setExpanded(true);

        alert.showAndWait();
    }

    // APPROVE CLAIM
    @FXML
    public void handleApproveClaim() {

        ClaimRow selectedClaim =
                claimsTable.getSelectionModel().getSelectedItem();

        if (selectedClaim == null) {
            showMessage("Please select a claim first.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selectedClaim.getStatus())) {
            showMessage("Only pending claims can be approved.");
            return;
        }

        String updateClaim =
                "UPDATE claims SET status = 'APPROVED' " +
                "WHERE claim_id = ? AND status = 'PENDING'";

        String updateItem =
                "UPDATE items SET status = 'CLAIMED' WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement claimStmt =
                         conn.prepareStatement(updateClaim);
                 PreparedStatement itemStmt =
                         conn.prepareStatement(updateItem)) {

                claimStmt.setInt(1, selectedClaim.getClaimId());

                int updated = claimStmt.executeUpdate();

                if (updated == 0) {
                    conn.rollback();
                    showMessage("This claim is no longer pending.");
                    loadClaims();
                    return;
                }

                itemStmt.setInt(1, selectedClaim.getItemId());
                itemStmt.executeUpdate();

                conn.commit();
                showMessage("Claim approved successfully!");

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

            loadClaims();
            loadItems();

        } catch (SQLException e) {
            showMessage("Error approving claim: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // REJECT CLAIM
    @FXML
    public void handleRejectClaim() {

        ClaimRow selectedClaim =
                claimsTable.getSelectionModel().getSelectedItem();

        if (selectedClaim == null) {
            showMessage("Please select a claim first.");
            return;
        }

        if (!"PENDING".equalsIgnoreCase(selectedClaim.getStatus())) {
            showMessage("Only pending claims can be rejected.");
            return;
        }

        String sql = """
                UPDATE claims
                SET status = 'REJECTED'
                WHERE claim_id = ?
                AND status = 'PENDING'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, selectedClaim.getClaimId());

            int updated = stmt.executeUpdate();

            showMessage(updated > 0
                    ? "Claim rejected successfully!"
                    : "This claim is no longer pending.");

            loadClaims();

        } catch (SQLException e) {
            showMessage("Error rejecting claim: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // CREATE ADMIN ACCOUNT
    @FXML
    public void handleCreateAdminAccount() {

        String fullName = adminNameField.getText().trim();
        String email = adminEmailField.getText().trim();
        String password = getAdminPassword();
        String confirmPassword = getConfirmAdminPassword();

        if (fullName.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Please fill in all fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showMessage("Please enter a valid email address.");
            return;
        }

        String passwordPattern =
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

        if (!password.matches(passwordPattern)) {
            showMessage(
                    "Password must contain 8+ characters, uppercase, " +
                    "lowercase, number, and special character (@#$%^&+=!)."
            );
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match.");
            return;
        }

        if (adminUserId <= 0) {
            showMessage("Administrator session is invalid. Please log in again.");
            return;
        }

        String checkAdminSql =
                "SELECT role FROM users WHERE user_id = ?";

        String insertSql = """
                INSERT INTO users
                (full_name, email, password_hash, role)
                VALUES (?, ?, ?, 'ADMIN')
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement checkStmt =
                         conn.prepareStatement(checkAdminSql)) {

                checkStmt.setInt(1, adminUserId);

                try (ResultSet rs = checkStmt.executeQuery()) {

                    if (!rs.next()
                            || !"ADMIN".equalsIgnoreCase(rs.getString("role"))) {
                        showMessage(
                                "Only an administrator can create another admin."
                        );
                        return;
                    }
                }
            }

            String hashedPassword =
                    BCrypt.hashpw(password, BCrypt.gensalt());

            try (PreparedStatement insertStmt =
                         conn.prepareStatement(insertSql)) {

                insertStmt.setString(1, fullName);
                insertStmt.setString(2, email);
                insertStmt.setString(3, hashedPassword);

                insertStmt.executeUpdate();

                showMessage("New administrator account created successfully!");

                adminNameField.clear();
                adminEmailField.clear();
                adminPasswordField.clear();
                visibleAdminPasswordField.clear();
                confirmAdminPasswordField.clear();
                visibleConfirmAdminPasswordField.clear();
            }

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                showMessage("This email address is already registered.");
            } else {
                showMessage("Error creating admin account: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // BACK BUTTON
    @FXML
    public void handleBack() {
        returnToLogin();
    }

    // LOGOUT BUTTON
    @FXML
    public void handleLogout() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Logout");
        alert.setHeaderText("Administrator Logout");
        alert.setContentText("Are you sure you want to logout?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                adminUserId = 0;
                returnToLogin();
            }
        });
    }

    // RETURN TO LOGIN
    private void returnToLogin() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/login-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) claimsTable.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("University Lost and Found - Login");
            stage.centerOnScreen();
            stage.show();

            adminUserId = 0;

        } catch (Exception e) {
            showMessage("Could not return to login page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showMessage(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    // CLAIM MODEL
    public static class ClaimRow {

        private final int claimId;
        private final int itemId;
        private final String itemName;
        private final String claimant;
        private final String email;
        private final String description;
        private final String proofOfOwnership;
        private final String status;
        private final Timestamp claimDate;

        public ClaimRow(int claimId, int itemId, String itemName,
                        String claimant, String email, String description,
                        String proofOfOwnership, String status,
                        Timestamp claimDate) {

            this.claimId = claimId;
            this.itemId = itemId;
            this.itemName = itemName;
            this.claimant = claimant;
            this.email = email;
            this.description = description;
            this.proofOfOwnership = proofOfOwnership;
            this.status = status;
            this.claimDate = claimDate;
        }

        public int getClaimId() { return claimId; }
        public int getItemId() { return itemId; }
        public String getItemName() { return itemName; }
        public String getClaimant() { return claimant; }
        public String getEmail() { return email; }
        public String getDescription() { return description; }
        public String getProofOfOwnership() { return proofOfOwnership; }
        public String getStatus() { return status; }
        public Timestamp getClaimDate() { return claimDate; }
    }

    // ITEM MODEL
    public static class ItemRow {

        private final int itemId;
        private final String itemName;
        private final String itemType;
        private final String category;
        private final String location;
        private final String status;
        private final String reporter;

        public ItemRow(int itemId, String itemName, String itemType,
                       String category, String location, String status,
                       String reporter) {

            this.itemId = itemId;
            this.itemName = itemName;
            this.itemType = itemType;
            this.category = category;
            this.location = location;
            this.status = status;
            this.reporter = reporter;
        }

        public int getItemId() { return itemId; }
        public String getItemName() { return itemName; }
        public String getItemType() { return itemType; }
        public String getCategory() { return category; }
        public String getLocation() { return location; }
        public String getStatus() { return status; }
        public String getReporter() { return reporter; }
    }
}
