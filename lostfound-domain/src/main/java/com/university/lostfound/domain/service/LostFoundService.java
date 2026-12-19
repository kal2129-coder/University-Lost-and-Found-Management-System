
package com.university.lostfound.domain.service;

import com.university.lostfound.domain.model.ItemStatus;

public class LostFoundService {

    // Check whether an item can be claimed
    public boolean canClaim(ItemStatus status) {
        return status == ItemStatus.FOUND;
    }

    // Validate a claim request
    public boolean validateClaim(ItemStatus status, int itemId, int userId) {

        if (itemId <= 0 || userId <= 0) {
            return false;
        }

        return canClaim(status);
    }
}
