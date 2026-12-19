
package com.university.lostfound.domain.model;

import java.time.LocalDate;

public class Claim {

    private int claimId;
    private int itemId;
    private int userId;
    private String claimDescription;
    private LocalDate claimDate;
    private String status;

    public Claim(int claimId, int itemId, int userId,
                 String description, LocalDate claimDate,
                 String status) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.claimDescription = description;
        this.claimDate = claimDate;
        this.status = status;
    }

    public Claim(int claimId, int itemId, int userId,
                 String claimDescription) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.claimDescription = claimDescription;
        this.claimDate = null;
        this.status = "PENDING";
    }

    public int getClaimId() {
        return claimId;
    }

    public int getItemId() {
        return itemId;
    }

    public int getUserId() {
        return userId;
    }

    public String getDescription() {
        return claimDescription;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public String getClaimDescription() {
        return claimDescription;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

