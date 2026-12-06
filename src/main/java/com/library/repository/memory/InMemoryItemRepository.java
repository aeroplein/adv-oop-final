package com.library.repository.memory;

import com.library.contract.Searchable;
import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.repository.ItemRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class InMemoryItemRepository implements ItemRepository, Searchable<LibraryItem> {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();

    @Override
    public Optional<LibraryItem> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public void save(LibraryItem item) {
        items.put(item.id(), item);
    }

    @Override
    public List<LibraryItem> search(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        if (term.isEmpty()) {
            throw new IllegalArgumentException("Search query must not be blank");
        }
        return items.values().stream()
                .filter(item -> item.title().toLowerCase(Locale.ROOT).contains(term)
                        || (item instanceof Book book && book.author().toLowerCase(Locale.ROOT).contains(term)))
                .toList();
    }
}
