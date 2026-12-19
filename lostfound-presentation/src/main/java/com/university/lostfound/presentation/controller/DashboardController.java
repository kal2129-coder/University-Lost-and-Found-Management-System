
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardController {

    // Dashboard labels
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Label messageLabel;

    // Statistics labels
    @FXML private Label lostCountLabel;
    @FXML private Label foundCountLabel;
    @FXML private Label claimsCountLabel;
    @FXML private Label approvedCountLabel;

    // Recent items table
    @FXML private TableView<RecentItem> recentItemsTable;
    @FXML private TableColumn<RecentItem, String> itemNameColumn;
    @FXML private TableColumn<RecentItem, String> categoryColumn;
    @FXML private TableColumn<RecentItem, String> typeColumn;
    @FXML private TableColumn<RecentItem, String> locationColumn;
    @FXML private TableColumn<RecentItem, String> dateColumn;

    // Recent claims table
    @FXML private TableView<RecentClaim> recentClaimsTable;
    @FXML private TableColumn<RecentClaim, String> claimItemColumn;
    @FXML private TableColumn<RecentClaim, String> claimStatusColumn;
    @FXML private TableColumn<RecentClaim, String> claimDateColumn;

    // Logged-in user information
    private int loggedInUserId;
    private String loggedInUserName;
    private String loggedInUserRole;

    // Set logged-in user details
    public void setUserDetails(int userId, String fullName, String role) {

        this.loggedInUserId = userId;
        this.loggedInUserName = fullName;
        this.loggedInUserRole = role;

        welcomeLabel.setText("Welcome, " + fullName);
        roleLabel.setText("Role: " + role);

        loadStatistics();
        loadRecentItems();
        loadRecentClaims();
    }

    // Initialize dashboard tables
    @FXML
    public void initialize() {

        itemNameColumn.setCellValueFactory(
                cell -> cell.getValue().itemNameProperty()
        );

        categoryColumn.setCellValueFactory(
                cell -> cell.getValue().categoryProperty()
        );

        typeColumn.setCellValueFactory(
                cell -> cell.getValue().typeProperty()
        );

        locationColumn.setCellValueFactory(
                cell -> cell.getValue().locationProperty()
        );

        dateColumn.setCellValueFactory(
                cell -> cell.getValue().dateProperty()
        );

        claimItemColumn.setCellValueFactory(
                cell -> cell.getValue().itemNameProperty()
        );

        claimStatusColumn.setCellValueFactory(
                cell -> cell.getValue().statusProperty()
        );

        claimDateColumn.setCellValueFactory(
                cell -> cell.getValue().dateProperty()
        );
    }

    // Load dashboard statistics
    private void loadStatistics() {

        String lostSql = """
                SELECT COUNT(*)
                FROM items
                WHERE reported_by = ?
                  AND report_type = 'LOST'
                """;

        String foundSql = """
                SELECT COUNT(*)
                FROM items
                WHERE reported_by = ?
                  AND report_type = 'FOUND'
                """;

        String claimsSql = """
                SELECT COUNT(*)
                FROM claims
                WHERE user_id = ?
                """;

        String approvedSql = """
                SELECT COUNT(*)
                FROM claims
                WHERE user_id = ?
                  AND status = 'APPROVED'
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            lostCountLabel.setText(
                    String.valueOf(getCount(connection, lostSql))
            );

            foundCountLabel.setText(
                    String.valueOf(getCount(connection, foundSql))
            );

            claimsCountLabel.setText(
                    String.valueOf(getCount(connection, claimsSql))
            );

            approvedCountLabel.setText(
                    String.valueOf(getCount(connection, approvedSql))
            );

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not load dashboard statistics.");
        }
    }

    // Helper method for counting records belonging to the logged-in user
    private int getCount(Connection connection, String sql)
            throws Exception {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, loggedInUserId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return 0;
    }

    // Load the latest five reported items
    private void loadRecentItems() {

        ObservableList<RecentItem> items =
                FXCollections.observableArrayList();

        String sql = """
                SELECT item_name, category, report_type,
                       location, report_date
                FROM items
                ORDER BY created_at DESC
                LIMIT 5
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                items.add(new RecentItem(
                        result.getString("item_name"),
                        result.getString("category"),
                        result.getString("report_type"),
                        result.getString("location"),
                        result.getString("report_date")
                ));
            }

            recentItemsTable.setItems(items);

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not load recent items.");
        }
    }

    // Load the latest five claims submitted by this user
    private void loadRecentClaims() {

        ObservableList<RecentClaim> claims =
                FXCollections.observableArrayList();

        String sql = """
                SELECT i.item_name, c.status, c.created_at
                FROM claims c
                JOIN items i ON c.item_id = i.item_id
                WHERE c.user_id = ?
                ORDER BY c.created_at DESC
                LIMIT 5
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, loggedInUserId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    claims.add(new RecentClaim(
                            result.getString("item_name"),
                            result.getString("status"),
                            result.getString("created_at")
                    ));
                }
            }

            recentClaimsTable.setItems(claims);

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not load recent claims.");
        }
    }

    // Open Lost Items page
    @FXML
    private void showLostItems() {
        openPage("Lost Item");
    }

    // Open Found Items page
    @FXML
    private void showFoundItems() {
        openPage("Found Item");
    }

    // Open Claims page
    @FXML
    private void showClaims() {
        openPage("Claims");
    }

    // Open Search Items page
    @FXML
    private void showSearch() {
        openPage("Search Item");
    }

    // Navigate between dashboard pages
    private void openPage(String page) {

        try {

            String fxmlFile;

            switch (page) {

                case "Lost Item":
                    fxmlFile = "lost-item-view.fxml";
                    break;

                case "Found Item":
                    fxmlFile = "found-item-view.fxml";
                    break;

                case "Claims":
                    fxmlFile = "claim-view.fxml";
                    break;

                case "Search Item":
                    fxmlFile = "search-item-view.fxml";
                    break;

                default:
                    messageLabel.setText("Page not found.");
                    return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/university/lostfound/presentation/"
                                    + fxmlFile
                    )
            );

            Parent root = loader.load();

            switch (page) {

                case "Lost Item":
                    LostItemController lostController =
                            loader.getController();

                    lostController.setUserDetails(
                            loggedInUserId,
                            loggedInUserName,
                            loggedInUserRole
                    );
                    break;

                case "Found Item":
                    FoundItemController foundController =
                            loader.getController();

                    foundController.setUserDetails(
                            loggedInUserId,
                            loggedInUserName,
                            loggedInUserRole
                    );
                    break;

                case "Claims":
                    ClaimController claimController =
                            loader.getController();

                    claimController.setUserDetails(
                            loggedInUserId,
                            loggedInUserName,
                            loggedInUserRole
                    );
                    break;

                case "Search Item":
                    SearchItemController searchController =
                            loader.getController();

                    searchController.setUserDetails(
                            loggedInUserId,
                            loggedInUserName,
                            loggedInUserRole
                    );
                    break;
            }

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("University Lost and Found - " + page);

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not open " + page + " page.");
        }
    }

    // Back to dashboard
    @FXML
    private void handleBack() {

        messageLabel.setText("You are already on the Dashboard.");

        loadStatistics();
        loadRecentItems();
        loadRecentClaims();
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

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();

            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("University Lost and Found - Login");

            loggedInUserId = 0;
            loggedInUserName = null;
            loggedInUserRole = null;

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Could not log out.");
        }
    }

    // Recent item model
    public static class RecentItem {

        private final StringProperty itemName;
        private final StringProperty category;
        private final StringProperty type;
        private final StringProperty location;
        private final StringProperty date;

        public RecentItem(String itemName, String category,
                          String type, String location, String date) {

            this.itemName = new SimpleStringProperty(itemName);
            this.category = new SimpleStringProperty(category);
            this.type = new SimpleStringProperty(type);
            this.location = new SimpleStringProperty(location);
            this.date = new SimpleStringProperty(date);
        }

        public StringProperty itemNameProperty() {
            return itemName;
        }

        public StringProperty categoryProperty() {
            return category;
        }

        public StringProperty typeProperty() {
            return type;
        }

        public StringProperty locationProperty() {
            return location;
        }

        public StringProperty dateProperty() {
            return date;
        }
    }

    // Recent claim model
    public static class RecentClaim {

        private final StringProperty itemName;
        private final StringProperty status;
        private final StringProperty date;

        public RecentClaim(String itemName, String status, String date) {

            this.itemName = new SimpleStringProperty(itemName);
            this.status = new SimpleStringProperty(status);
            this.date = new SimpleStringProperty(date);
        }

        public StringProperty itemNameProperty() {
            return itemName;
        }

        public StringProperty statusProperty() {
            return status;
        }

        public StringProperty dateProperty() {
            return date;
        }
    }
}
