package com.library.repository;

import com.library.model.Book;

import java.util.Optional;

public interface BookRepository {
    Optional<Book> findById(String id);

    void save(Book book);
}
