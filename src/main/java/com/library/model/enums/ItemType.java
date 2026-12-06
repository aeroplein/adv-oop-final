package com.library.model.enums;

public enum ItemType {
    BOOK(14),
    DVD(7),
    MAGAZINE(3);

    private final int loanPeriodDays;

    ItemType(int loanPeriodDays) {
        this.loanPeriodDays = loanPeriodDays;
    }

    public int loanPeriodDays() {
        return loanPeriodDays;
    }
}
