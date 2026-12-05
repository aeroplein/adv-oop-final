package com.library.service.notification;

import com.library.model.BorrowRecord;

public final class ConsoleNotificationService implements NotificationService {
    private static final System.Logger LOGGER =
            System.getLogger(ConsoleNotificationService.class.getName());

    @Override
    public void loanReturned(BorrowRecord record) {
        LOGGER.log(System.Logger.Level.INFO, "A book was returned.");
    }
}
