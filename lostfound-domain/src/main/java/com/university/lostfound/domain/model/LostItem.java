
package com.university.lostfound.domain.model;

public class LostItem {

    private int itemId;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private String dateLost;
    private int reportedBy;
    private ItemStatus status;

    public LostItem(int itemId, String itemName,
                    String description, String category,
                    String location, String dateLost,
                    int reportedBy) {

        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.dateLost = dateLost;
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

    public String getDateLost() {
        return dateLost;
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
package com.university.lostfound.domain.model;

public class LostItem {

    private int itemId;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private String dateLost;
    private int reportedBy;
    private ItemStatus status;

    // Constructor
    public LostItem(
            int itemId,
            String itemName,
            String description,
            String category,
            String location,
            String dateLost,
            int reportedBy) {

        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.dateLost = dateLost;
        this.reportedBy = reportedBy;
        this.status = ItemStatus.LOST;
    }

    // Getters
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

    public String getDateLost() {
        return dateLost;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public ItemStatus getStatus() {
        return status;
    }

    // Update status
    public void setStatus(ItemStatus status) {
        this.status = status;
    }
}
