package com.university.lostfound.application.repository;

import java.util.Optional;
import com.university.lostfound.domain.model.FoundItem;

public interface FoundItemRepository {

    Optional<FoundItem> findById(int itemId);

}
