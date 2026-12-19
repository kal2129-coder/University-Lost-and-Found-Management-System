package com.university.lostfound.application.service;

import com.university.lostfound.domain.model.FoundItem;
import java.time.LocalDate;

public class ReportFoundItemUseCase {

    public FoundItem execute(int id, String name, String description,
                             String category, String location,
                             LocalDate reportDate, int reportedBy) {

        return new FoundItem(
                id,
                name,
                description,
                category,
                location,
                reportDate,
                reportedBy
        );
    }
}