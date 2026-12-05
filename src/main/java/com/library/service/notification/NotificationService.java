package com.library.service.notification;

import com.library.model.BorrowRecord;

@FunctionalInterface
public interface NotificationService {
    void loanReturned(BorrowRecord record);
}
