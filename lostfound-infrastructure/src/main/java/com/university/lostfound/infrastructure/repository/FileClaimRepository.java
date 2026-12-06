package main.java.com.university.lostfound.infrastructure.repository;

import java.util.ArrayList;
import java.util.List;

import com.university.lostfound.domain.model.Claim;
import com.university.lostfound.application.repository.ClaimRepository;

public class FileClaimRepository implements ClaimRepository {

    private final List<Claim> claims = new ArrayList<>();

    @Override
    public void save(Claim claim) {
        claims.add(claim);
    }

    public List<Claim> findAll() {
        return new ArrayList<>(claims);
    }
}

