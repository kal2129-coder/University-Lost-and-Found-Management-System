package com.university.lostfound.infrastructure.repository;

import com.university.lostfound.application.repository.ClaimRepository;
import com.university.lostfound.domain.model.Claim;
import com.university.lostfound.infrastructure.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MySQLClaimRepository implements ClaimRepository {

    private static final String INSERT_CLAIM_SQL =
            "INSERT INTO claims " +
            "(item_id, user_id, claim_description, proof_of_ownership, status) " +
            "SELECT i.item_id, ?, ?, ?, 'PENDING' " +
            "FROM items i " +
            "WHERE i.item_id = ? " +
            "AND i.report_type = 'FOUND' " +
            "AND i.status = 'FOUND' " +
            "AND i.reported_by <> ? " +
            "AND NOT EXISTS (" +
            "    SELECT 1 FROM claims c " +
            "    WHERE c.item_id = i.item_id " +
            "    AND c.user_id = ? " +
            "    AND c.status = 'PENDING'" +
            ")";

    @Override
    public boolean save(Claim claim) {

        if (claim == null) {
            throw new IllegalArgumentException("Claim cannot be null.");
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(INSERT_CLAIM_SQL)) {

            statement.setInt(1, claim.getUserId());
            statement.setString(2, claim.getClaimDescription());
            statement.setString(3, claim.getProofOfOwnership());
            statement.setInt(4, claim.getItemId());
            statement.setInt(5, claim.getUserId());
            statement.setInt(6, claim.getUserId());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save the claim to the database.",
                    e
            );
        }
    }
}