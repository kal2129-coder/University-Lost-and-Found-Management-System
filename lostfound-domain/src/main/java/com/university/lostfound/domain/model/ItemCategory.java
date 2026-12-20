package com.university.lostfound.domain.model;

public class ItemCategory {

    private int categoryId;
    private String categoryName;
    private String description;

    public ItemCategory(int categoryId, String categoryName, String description) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setCategoryName(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.categoryName = categoryName.trim();
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isValid() {
        return categoryName != null && !categoryName.isBlank();
    }
}