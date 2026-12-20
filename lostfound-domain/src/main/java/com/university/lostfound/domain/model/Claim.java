
package com.university.lostfound.domain.model;

import java.time.LocalDate;

public class Claim {

    private int claimId;
    private int itemId;
    private int userId;
    private String claimDescription;
    private String proofOfOwnership;
    private LocalDate claimDate;
    private String status;

    // Constructor with all claim information
    public Claim(
            int claimId,
            int itemId,
            int userId,
            String description,
            String proofOfOwnership,
            LocalDate claimDate,
            String status) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.claimDescription = description;
        this.proofOfOwnership = proofOfOwnership;
        this.claimDate = claimDate;
        this.status = status;
    }

    // Preserve the previous constructor
    public Claim(
            int claimId,
            int itemId,
            int userId,
            String description,
            LocalDate claimDate,
            String status) {

        this(
                claimId,
                itemId,
                userId,
                description,
                null,
                claimDate,
                status
        );
    }

    // Preserve the previous constructor
    public Claim(
            int claimId,
            int itemId,
            int userId,
            String claimDescription) {

        this(
                claimId,
                itemId,
                userId,
                claimDescription,
                null,
                null,
                "PENDING"
        );
    }

    // Constructor for a new claim with ownership proof
    public Claim(
            int itemId,
            int userId,
            String claimDescription,
            String proofOfOwnership) {

        this(
                0,
                itemId,
                userId,
                claimDescription,
                proofOfOwnership,
                LocalDate.now(),
                "PENDING"
        );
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

    public String getClaimDescription() {
        return claimDescription;
    }

    public String getProofOfOwnership() {
        return proofOfOwnership;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public String getStatus() {
        return status;
    }

    public void setProofOfOwnership(String proofOfOwnership) {
        this.proofOfOwnership = proofOfOwnership;
    }

    public void setStatus(String status) {
        if (status == null ||
                !(status.equals("PENDING")
                || status.equals("APPROVED")
                || status.equals("REJECTED"))) {

            throw new IllegalArgumentException(
                    "Invalid claim status."
            );
        }

        this.status = status;
    }

    // Check whether ownership evidence has been provided
    public boolean hasProofOfOwnership() {
        return proofOfOwnership != null
                && !proofOfOwnership.isBlank();
    }

    // Validate the basic claim information
    public boolean isValid() {
        return itemId > 0
                && userId > 0
                && claimDescription != null
                && claimDescription.trim().length() >= 10
                && hasProofOfOwnership()
                && proofOfOwnership.trim().length() >= 10;
    }
}
