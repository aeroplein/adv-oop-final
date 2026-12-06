package com.library.repository;

import com.library.model.LibraryItem;

import java.util.Optional;

public interface ItemRepository {
    Optional<LibraryItem> findById(String id);

    void save(LibraryItem item);
}
