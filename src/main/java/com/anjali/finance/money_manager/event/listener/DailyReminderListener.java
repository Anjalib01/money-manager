package com.anjali.finance.money_manager.event.listener;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.DailyReminderEvent;
import com.anjali.finance.money_manager.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DailyReminderListener {

    private final EmailService emailService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Async
    @EventListener
    public void handleDailyReminder(DailyReminderEvent event) {

        ProfileEntity profile = event.getProfile();

        try {
            String body = buildReminderEmail(profile.getFirstName());
            emailService.sendMail(
                    profile.getEmail(),
                    "Reminder: Don’t forget to add today’s expenses",
                    body
            );
        } catch (Exception ex) {
            log.error("Failed to send reminder to {}", profile.getEmail(), ex);
        }
    }

    private String buildReminderEmail(String name) {
        return "Hi "+name+",<br><br>"
                + "This is a friendly reminder to add your income and expense for today in Money Manager.<br><br>"
                + "<a href='"+frontendUrl+"' style='display:inline-block;padding:10px 20px;" +
                "background-color:#4CAF50;color:#fff;text-decoration:none;" +
                "border-radius:5px;font-weight:bold;'>Go To Money Manager</a>"
                + "<br><br>Best Regards, <br>Money Manager Team";
    }
}
