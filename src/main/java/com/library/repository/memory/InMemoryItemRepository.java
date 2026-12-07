package com.library.repository.memory;

import com.library.contract.Searchable;
import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.repository.ItemRepository;
import com.library.validation.LibraryInput;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class InMemoryItemRepository implements ItemRepository, Searchable<LibraryItem> {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();

    @Override
    public Optional<LibraryItem> findById(String id) {
        return Optional.ofNullable(items.get(LibraryInput.requireText(id, "item ID").strip()));
    }

    @Override
    public void save(LibraryItem item) {
        LibraryInput.requirePresent(item, "Item");
        items.put(LibraryInput.requireText(item.id(), "item ID").strip(), item);
    }

    @Override
    public List<LibraryItem> search(String query) {
        String term = LibraryInput.requireText(query, "Search query").strip().toLowerCase(Locale.ROOT);
        return items.values().stream()
                .filter(item -> item.title().toLowerCase(Locale.ROOT).contains(term)
                        || (item instanceof Book book && book.author().toLowerCase(Locale.ROOT).contains(term)))
                .toList();
    }
}
