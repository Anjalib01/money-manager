package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.ExpenseDTO;
import com.anjali.finance.money_manager.dto.IncomeDTO;
import com.anjali.finance.money_manager.dto.RecentTransactionDTO;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.projection.TransactionView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public Map<String, Object> getDashboardData(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        Map<String, Object> returnValue = new LinkedHashMap<>();

        List<IncomeDTO> latestIncomes = incomeService.getLatest5ExpensesForCurrentUser();
        List<ExpenseDTO> latestExpense = expenseService.getLatest5ExpensesForCurrentUser();

        BigDecimal totalIncome = incomeService.getTotalIncomeForCurrentUser();
        BigDecimal totalExpense = expenseService.getTotalExpenseForCurrentUser();

        List<RecentTransactionDTO> recentTransactions =
                Stream.concat(
                        latestIncomes.stream().map(income -> mapToRecentTransaction((TransactionView) income, currentProfile.getId(), "income")),
                        latestExpense.stream().map(expense -> mapToRecentTransaction((TransactionView) expense, currentProfile.getId(), "expense"))
                )
                        .sorted(Comparator.comparing(RecentTransactionDTO::getDate).reversed())
                        .toList();

        returnValue.put("totalBalance", totalIncome.subtract(totalExpense));
        returnValue.put("totalIncome", totalIncome);
        returnValue.put("totalExpense", totalExpense);
        returnValue.put("recent5Expenses", latestExpense);
        returnValue.put("recent5Incomes", latestIncomes);
        returnValue.put("recentTransactions", recentTransactions);
        return returnValue;
    }

    private RecentTransactionDTO mapToRecentTransaction(TransactionView tx, Long profileId, String type) {
        return RecentTransactionDTO.builder()
                .id(tx.getId())
                .profileId(profileId)
                .icon(tx.getIcon())
                .name(tx.getName())
                .amount(tx.getAmount())
                .date(tx.getDate())
                .createdAt(tx.getCreatedAt())
                .updatedAt(tx.getUpdatedAt())
                .type(type)
                .build();
    }

}
