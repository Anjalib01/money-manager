package com.anjali.finance.money_manager.event.listener;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.UserRegisteredEvent;
import com.anjali.finance.money_manager.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
@RequiredArgsConstructor
public class UserRegisteredEventListener {

    private final EmailService emailService;

    @Value("${app.activation.url}")
    private String activationUrl;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(UserRegisteredEvent event){

        ProfileEntity profile = event.getProfile();
        try {
            emailService.sendMail(profile.getEmail(), "Activate your account - moneymanager",
                    activationUrl+"/api/v1/profile/activate?token=" + profile.getActivationToken());

        } catch (Exception e) {
            log.error("Email failed for userId={}", profile.getId(), e);
        }
    }
}
