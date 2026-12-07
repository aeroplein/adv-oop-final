package com.library.observer;

public interface LibrarySubject {
    void addObserver(LibraryObserver observer);

    void removeObserver(LibraryObserver observer);
}
