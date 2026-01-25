package com.anjali.finance.money_manager.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FilterDTO {
    private String type;
    private LocalDate starDate;
    private LocalDate endDate;
    private String keyword;
    private String sortField; //date, amount, time
    private String sortOrder;
}
