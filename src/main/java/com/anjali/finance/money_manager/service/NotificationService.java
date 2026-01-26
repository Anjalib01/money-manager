package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.DailyReminderEvent;
import com.anjali.finance.money_manager.event.model.DailySummaryEvent;
import com.anjali.finance.money_manager.repo.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;

@RequiredArgsConstructor
@Service
@Slf4j
public class NotificationService {

    private final EmailService emailService;
    private final ExpenseService expenseService;
    private final ProfileRepository profileRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 20 * * *", zone = "IST")
    public  void  sendDailyIncomeExpenseReminder(){

        log.info("Job started: Daily Income Expense Reminder");

        int page = 0;
        int size = 200;
        Page<ProfileEntity> profilePage;

        do {
            profilePage = profileRepository.findByIsActiveTrue(PageRequest.of(page, size));

            for (ProfileEntity profile : profilePage.getContent()) {
                eventPublisher.publishEvent(new DailyReminderEvent(profile));
            }

            page++;
        } while (profilePage.hasNext());

    }


    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Kolkata")
    public void sendDailyExpenseSummary() {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        log.info("Job started: Daily Expense Summary for active users");

        int page = 0;
        int size = 200;
        Page<ProfileEntity> profilePage;

        do {
            profilePage = profileRepository.findByIsActiveTrue(PageRequest.of(page, size));

            for (ProfileEntity profile : profilePage.getContent()) {
                eventPublisher.publishEvent(new DailySummaryEvent(profile, today));
            }

            page++;

        } while (profilePage.hasNext());

        log.info("Job completed: Daily Expense Summary");
    }

}
