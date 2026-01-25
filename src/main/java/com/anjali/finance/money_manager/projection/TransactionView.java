package com.anjali.finance.money_manager.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface TransactionView {
    Long getId();
    String getIcon();
    String getName();
    BigDecimal getAmount();
    LocalDate getDate();
    LocalDateTime getCreatedAt();
    LocalDateTime getUpdatedAt();
}
