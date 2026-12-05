package com.library.repository.memory;

import com.library.contract.Searchable;
import com.library.model.Book;
import com.library.repository.BookRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookRepository implements BookRepository, Searchable<Book> {
    private final Map<String, Book> books = new LinkedHashMap<>();

    @Override
    public Optional<Book> findById(String id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public void save(Book book) {
        books.put(book.id(), book);
    }

    @Override
    public List<Book> search(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        if (term.isEmpty()) {
            throw new IllegalArgumentException("Search query must not be blank");
        }
        return books.values().stream()
                .filter(book -> book.title().toLowerCase(Locale.ROOT).contains(term)
                        || book.author().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }
}
