
package com.university.lostfound.application.service;

import com.university.lostfound.domain.model.FoundItem;

public class ReportFoundItemUseCase {

    public FoundItem execute(
            int itemId,
            String itemName,
            String description,
            String category,
            String location,
            String dateFound,
            int reportedBy) {

        return new FoundItem(
                itemId,
                itemName,
                description,
                category,
                location,
                dateFound,
                reportedBy
        );
    }
}

