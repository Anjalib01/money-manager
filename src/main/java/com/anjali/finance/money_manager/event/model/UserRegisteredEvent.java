package com.anjali.finance.money_manager.event.model;

import com.anjali.finance.money_manager.entity.ProfileEntity;

public class UserRegisteredEvent {

    private final ProfileEntity profile;

    public UserRegisteredEvent(ProfileEntity profile) {
        this.profile = profile;
    }

    public ProfileEntity getProfile() {
        return profile;
    }
}
