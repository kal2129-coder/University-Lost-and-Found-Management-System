
package com.university.lostfound.application.service;

import com.university.lostfound.domain.model.LostItem;

public class ReportLostItemUseCase {

    public LostItem execute(
            int itemId,
            String itemName,
            String description,
            String category,
            String location,
            String dateLost,
            int reportedBy) {

        return new LostItem(
                itemId,
                itemName,
                description,
                category,
                location,
                dateLost,
                reportedBy
        );
    }
}
