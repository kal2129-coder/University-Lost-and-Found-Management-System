
package com.university.lostfound.domain.model;

import java.time.LocalDate;

public class Claim {

    private int claimId;
    private int itemId;
    private int userId;
    private String description;
    private LocalDate claimDate;
    private String status;

    public Claim(int claimId, int itemId, int userId,
                 String description, LocalDate claimDate,
                 String status) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.description = description;
        this.claimDate = claimDate;
        this.status = status;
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
        return description;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public String getStatus() {
        return status;
    }
}

