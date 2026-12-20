
package com.university.lostfound.presentation.controller;

import com.university.lostfound.infrastructure.database.DatabaseConnection;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SearchItemController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TableView<ItemRow> itemTable;

    @FXML private TableColumn<ItemRow, Integer> idColumn;
    @FXML private TableColumn<ItemRow, String> nameColumn;
    @FXML private TableColumn<ItemRow, String> categoryColumn;
    @FXML private TableColumn<ItemRow, String> locationColumn;
    @FXML private TableColumn<ItemRow, String> typeColumn;
    @FXML private TableColumn<ItemRow, String> statusColumn;

    @FXML private Label messageLabel;

    private int loggedInUserId;
    private String loggedInUserName;
    private String loggedInUserRole;

    public void setUserDetails(int userId, String fullName, String role) {
        loggedInUserId = userId;
        loggedInUserName = fullName;
        loggedInUserRole = role;
    }

    @FXML
    public void initialize() {

        categoryComboBox.getItems().addAll(
                "All",
                "Electronics",
                "Books",
                "Clothing",
                "Bags",
                "Documents",
                "Accessories",
                "Other"
        );

        categoryComboBox.setValue("All");

        typeComboBox.getItems().addAll(
                "All",
                "LOST",
                "FOUND"
        );

        typeComboBox.setValue("All");

        // Display the actual database item_id.
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemId")
        );

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("itemName")
        );

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        locationColumn.setCellValueFactory(
                new PropertyValueFactory<>("location")
        );

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("reportType")
        );

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        searchItems();
    }

    @FXML
    private void handleSearch() {
        searchItems();
    }

    @FXML
    private void handleClear() {

        searchField.clear();
        categoryComboBox.setValue("All");
        typeComboBox.setValue("All");

        searchItems();
    }

    private void searchItems() {

        String keyword = searchField.getText().trim();
        String category = categoryComboBox.getValue();
        String type = typeComboBox.getValue();

        StringBuilder sql = new StringBuilder("""
                SELECT item_id, item_name, category,
                       location, report_type, status
                FROM items
                WHERE 1 = 1
                """);

        if (!keyword.isEmpty()) {
            sql.append("""
                    AND (
                        item_name LIKE ?
                        OR description LIKE ?
                        OR location LIKE ?
                    )
                    """);
        }

        if (category != null && !category.equals("All")) {
            sql.append(" AND category = ?");
        }

        if (type != null && !type.equals("All")) {
            sql.append(" AND report_type = ?");
        }

        // Display items by database ID: smallest ID first.
        sql.append(" ORDER BY item_id ASC");

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql.toString())
        ) {

            int index = 1;

            if (!keyword.isEmpty()) {

                String searchValue = "%" + keyword + "%";

                statement.setString(index++, searchValue);
                statement.setString(index++, searchValue);
                statement.setString(index++, searchValue);
            }

            if (category != null && !category.equals("All")) {
                statement.setString(index++, category);
            }

            if (type != null && !type.equals("All")) {
                statement.setString(index++, type);
            }

            try (ResultSet result = statement.executeQuery()) {

                var items =
                        FXCollections.<ItemRow>observableArrayList();

                while (result.next()) {

                    items.add(new ItemRow(
                            result.getInt("item_id"),
                            result.getString("item_name"),
                            result.getString("category"),
                            result.getString("location"),
                            result.getString("report_type"),
                            result.getString("status")
                    ));
                }

                itemTable.setItems(items);

                messageLabel.setText(
                        items.size() + " item(s) found."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Search failed. Check the terminal."
            );
        }
    }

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

            Stage stage =
                    (Stage) messageLabel.getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));

            stage.setTitle(
                    "University Lost and Found - Dashboard"
            );

        } catch (Exception e) {

            e.printStackTrace();

            messageLabel.setText(
                    "Could not return to dashboard."
            );
        }
    }

    public static class ItemRow {

        private final int itemId;
        private final String itemName;
        private final String category;
        private final String location;
        private final String reportType;
        private final String status;

        public ItemRow(
                int itemId,
                String itemName,
                String category,
                String location,
                String reportType,
                String status
        ) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.category = category;
            this.location = location;
            this.reportType = reportType;
            this.status = status;
        }

        public int getItemId() {
            return itemId;
        }

        public String getItemName() {
            return itemName;
        }

        public String getCategory() {
            return category;
        }

        public String getLocation() {
            return location;
        }

        public String getReportType() {
            return reportType;
        }

        public String getStatus() {
            return status;
        }
    }
}
