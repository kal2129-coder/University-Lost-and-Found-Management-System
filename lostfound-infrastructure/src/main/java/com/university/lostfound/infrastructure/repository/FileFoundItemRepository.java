package com.university.lostfound.infrastructure.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.university.lostfound.domain.model.FoundItem;
import com.university.lostfound.application.repository.FoundItemRepository;

public class FileFoundItemRepository implements FoundItemRepository {

    private final List<FoundItem> items = new ArrayList<>();

    public void save(FoundItem item) {
        items.add(item);
    }

    public List<FoundItem> findAll() {
        return new ArrayList<>(items);
    }

    public Optional<FoundItem> findById(int itemId) {
        return items.stream()
                .filter(item -> item.getItemId() == itemId)
                .findFirst();
    }
}
