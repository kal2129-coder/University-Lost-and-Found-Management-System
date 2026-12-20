
package com.university.lostfound.application.service;

import com.university.lostfound.domain.model.LostItem;
import java.time.LocalDate;

public class ReportLostItemUseCase {

    public LostItem execute(int id, String name, String description,
                            String category, String location,
                            LocalDate reportDate, int reportedBy) {

        return new LostItem(
                id, name, description, category,
                location, reportDate, reportedBy
        );
    }
}
