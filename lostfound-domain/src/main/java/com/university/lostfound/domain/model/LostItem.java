
package com.university.lostfound.domain.model;

import java.time.LocalDate;

public class LostItem {

    private int itemId;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private LocalDate reportDate;
    private int reportedBy;
    private ItemStatus status;

    public LostItem(int itemId, String itemName, String description,
                    String category, String location,
                    LocalDate reportDate, int reportedBy) {

        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.reportDate = reportDate;
        this.reportedBy = reportedBy;
        this.status = ItemStatus.LOST;
    }

    public int getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public ItemStatus getStatus() {
        return status;
    }
}
