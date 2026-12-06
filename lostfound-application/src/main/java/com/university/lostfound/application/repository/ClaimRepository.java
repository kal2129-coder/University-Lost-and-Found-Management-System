package com.university.lostfound.application.repository;

import com.university.lostfound.domain.model.Claim;

public interface ClaimRepository {
    void save(Claim claim);
}
