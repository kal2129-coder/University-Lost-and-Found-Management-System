
package com.university.lostfound.domain.model;

public class Claim {

    private int claimId;
    private int itemId;
    private int userId;
    private String claimDescription;
    private String status;

    public Claim(int claimId, int itemId, int userId,
                 String claimDescription) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.claimDescription = claimDescription;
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
