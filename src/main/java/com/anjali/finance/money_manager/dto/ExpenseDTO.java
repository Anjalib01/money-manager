package com.anjali.finance.money_manager.dto;

import com.anjali.finance.money_manager.projection.TransactionView;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExpenseDTO implements TransactionView {

    private Long id;
    private String icon;
    private String name;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String categoryName;
    private Long categoryId;
    private LocalDate date;
}
