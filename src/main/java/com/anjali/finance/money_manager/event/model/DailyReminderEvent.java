package com.anjali.finance.money_manager.event.model;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DailyReminderEvent {
    private final ProfileEntity profile;
}
