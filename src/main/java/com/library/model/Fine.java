package com.library.model;

import java.math.BigDecimal;

public record Fine(String loanId, String memberId, BigDecimal amount, boolean paid) {
}
