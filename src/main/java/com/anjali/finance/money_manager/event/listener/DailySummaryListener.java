package com.anjali.finance.money_manager.event.listener;

import com.anjali.finance.money_manager.entity.Expense;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.event.model.DailySummaryEvent;
import com.anjali.finance.money_manager.repo.ExpenseRepository;
import com.anjali.finance.money_manager.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DailySummaryListener {

    private final EmailService emailService;
    private final ExpenseRepository expenseRepository;

    @Async
    @EventListener
    public void handleDailySummary(DailySummaryEvent event) {

        ProfileEntity profile = event.getProfile();

        if (!Boolean.TRUE.equals(profile.getIsActive())) {
            return;
        }

        List<Expense> expenses = expenseRepository
                .findByProfileIdAndDate(profile.getId(), event.getDate());

        if (expenses.isEmpty()) {
            return;
        }

        try {
            String body = buildSummaryEmail(profile.getFirstName(), expenses);
            emailService.sendMail(
                    profile.getEmail(),
                    "Your Daily Expense Summary 🧾",
                    body
            );
        } catch (Exception ex) {
            log.error("Failed to send summary to {}", profile.getEmail(), ex);
        }
    }

    private String buildSummaryEmail(String name, List<Expense> expenses) {

        StringBuilder rows = new StringBuilder();
        BigDecimal total = BigDecimal.ZERO;
        int i = 1;

        for (Expense e : expenses) {
            rows.append("<tr>")
                    .append("<td>").append(i++).append("</td>")
                    .append("<td>").append(e.getName()).append("</td>")
                    .append("<td>").append(e.getAmount()).append("</td>")
                    .append("</tr>");

            total = total.add(e.getAmount());
        }

        return "<p>Hi " + name + ",</p>"
                + "<p>Here is a summary of your expenses for today:</p>"
                + "<table border='1' cellpadding='6' cellspacing='0' style='border-collapse:collapse;'>"
                + "<tr>"
                + "<th>S.No</th>"
                + "<th>Name</th>"
                + "<th>Amount</th>"
                + "</tr>"
                + rows
                + "<tr>"
                + "<td colspan='2'><b>Total</b></td>"
                + "<td colspan='2'><b>" + total + "</b></td>"
                + "</tr>"
                + "</table>"
                + "<br>"
                + "<p>Best regards,<br>Money Manager Team</p>";
    }



}
