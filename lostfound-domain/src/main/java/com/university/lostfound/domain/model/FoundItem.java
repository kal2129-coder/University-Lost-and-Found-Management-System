
package com.university.lostfound.domain.model;

public class FoundItem {

    private int itemId;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private String dateFound;
    private int reportedBy;
    private ItemStatus status;

    public FoundItem(int itemId, String itemName,
                     String description, String category,
                     String location, String dateFound,
                     int reportedBy) {

        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.dateFound = dateFound;
        this.reportedBy = reportedBy;
        this.status = ItemStatus.FOUND;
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

    public String getDateFound() {
        return dateFound;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }
}
