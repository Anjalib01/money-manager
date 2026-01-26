package com.anjali.finance.money_manager.event.model;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class DailySummaryEvent {
    private final ProfileEntity profile;
    private final LocalDate date;
}
