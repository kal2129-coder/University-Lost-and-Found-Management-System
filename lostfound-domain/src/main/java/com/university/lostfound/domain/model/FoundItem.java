package com.university.lostfound.domain.model;

import java.time.LocalDate;

public class FoundItem extends LostItem {

    public FoundItem(int id, String name, String description,
                     String category, String location,
                     LocalDate reportDate, int reportedBy) {

        super(id, name, description, category, location,
                reportDate, reportedBy, ItemStatus.FOUND);
    }

    public LocalDate getDateFound() {
        return getReportDate();
    }
}