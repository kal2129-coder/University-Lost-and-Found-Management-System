package com.university.lostfound.application.service;

import com.university.lostfound.application.repository.ClaimRepository;
import com.university.lostfound.domain.model.Claim;

public class ClaimItemUseCase {

    private final ClaimRepository claimRepository;

    public ClaimItemUseCase(ClaimRepository claimRepository) {
        if (claimRepository == null) {
            throw new IllegalArgumentException(
                    "Claim repository cannot be null."
            );
        }

        this.claimRepository = claimRepository;
    }

    public boolean execute(Claim claim) {

        if (claim == null) {
            throw new IllegalArgumentException(
                    "Claim cannot be null."
            );
        }

        if (!claim.isValid()) {
            throw new IllegalArgumentException(
                    "Please provide a valid claim description "
                    + "and proof of ownership."
            );
        }

        return claimRepository.save(claim);
    }
}
