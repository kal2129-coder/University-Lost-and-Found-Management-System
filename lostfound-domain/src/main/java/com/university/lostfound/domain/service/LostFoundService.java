
package com.university.lostfound.domain.service;

import com.university.lostfound.domain.model.ItemStatus;
import com.university.lostfound.domain.model.Claim;

public class LostFoundService {

    public boolean canClaim(ItemStatus status) {
        return status == ItemStatus.FOUND;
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
