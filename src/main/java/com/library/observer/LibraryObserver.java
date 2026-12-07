package com.library.observer;

@FunctionalInterface
public interface LibraryObserver {
    /**
     * Receives a notification after the library operation succeeds.
     * A runtime exception from this callback does not undo the operation
     * or stop delivery to other registered observers.
     */
    void onEvent(LibraryEvent event);
}
