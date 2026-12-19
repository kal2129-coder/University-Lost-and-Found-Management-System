package com.university.lostfound.domain.service;

import com.university.lostfound.domain.model.Claim;
import com.university.lostfound.domain.model.ItemStatus;

public class LostFoundService {

    public boolean canClaim(ItemStatus status) {
        return status == ItemStatus.FOUND;
    }

    public boolean validateClaim(ItemStatus status, int itemId, int userId) {

        if (itemId <= 0 || userId <= 0) {
            return false;
        }

        return canClaim(status);
    }

    public void approveClaim(Claim claim) {

        if (claim == null) {
            throw new IllegalArgumentException(
                "Claim cannot be null"
            );
        }

        if (!"PENDING".equals(claim.getStatus())) {
            throw new IllegalStateException(
                "Only pending claims can be approved"
            );
        }

        claim.setStatus("APPROVED");
    }

    public void rejectClaim(Claim claim) {

        if (claim == null) {
            throw new IllegalArgumentException(
                "Claim cannot be null"
            );
        }

        if (!"PENDING".equals(claim.getStatus())) {
            throw new IllegalStateException(
                "Only pending claims can be rejected"
            );
        }

        claim.setStatus("REJECTED");
    }
}
