package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.ExpenseDTO;
import com.anjali.finance.money_manager.dto.FilterDTO;
import com.anjali.finance.money_manager.entity.Category;
import com.anjali.finance.money_manager.entity.Expense;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.repo.CategoryRepository;
import com.anjali.finance.money_manager.repo.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final CategoryService categoryService;
    private final ExpenseRepository expenseRepository;
    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    public ExpenseDTO addExpense(ExpenseDTO expenseDTO){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        Category category = categoryRepository.findByIdAndProfileId(expenseDTO.getCategoryId(), currentProfile.getId())
                .orElseThrow(()-> new RuntimeException("Category not found"));

        Expense newExpense = toEntity(expenseDTO, currentProfile, category);
        newExpense = expenseRepository.save(newExpense);

        log.info("Expense added id={} for profileId={}", newExpense.getId(), currentProfile.getId());
        return toDTO(newExpense);
    }

    public List<ExpenseDTO> getCurrentMonthExpenseForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<Expense> list = expenseRepository.findByProfileIdAndDateBetween(
                currentProfile.getId(), startDate, endDate
        );

        log.info("Fetched {} expenses for profileId={}", list.size(), currentProfile.getId());
        return list.stream().map(this::toDTO).toList();
    }

    public void deleteExpense(Long expenseId){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(()->new RuntimeException("Expense not found"));

        if(!expense.getProfile().getId().equals(currentProfile.getId())){
            throw  new RuntimeException("Unauthorize to delete this expense");
        }
        expenseRepository.delete(expense);
        log.info("Deleted expense id={} for profileId={}", expenseId, currentProfile.getId());
    }

    public List<ExpenseDTO> getLatest5ExpensesForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<Expense> topExpenseList = expenseRepository.findTop5ByProfileIdOrderByDateDesc(currentProfile.getId());
        return topExpenseList.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalExpenseForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        BigDecimal totalExpenseByProfileId = expenseRepository.findTotalExpenseByProfileId(currentProfile.getId());
        return totalExpenseByProfileId != null ? totalExpenseByProfileId : BigDecimal.ZERO;
    }

    public List<ExpenseDTO> filterExpenses(FilterDTO filterDTO){
        ProfileEntity currentProfile = profileService.getCurrentProfile();

        LocalDate startDate = Optional.ofNullable(filterDTO.getStarDate())
                .orElse(LocalDate.MIN);

        LocalDate endDate = Optional.ofNullable(filterDTO.getEndDate())
                .orElse(LocalDate.now());

        String keyword = Optional.ofNullable(filterDTO.getKeyword())
                .orElse("");

        String sortField = Optional.ofNullable(filterDTO.getSortField())
                .orElse("date");

        Sort.Direction direction = "desc".equalsIgnoreCase(filterDTO.getSortOrder())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sort = Sort.by(direction, sortField);

        List<Expense> filteredExpenseList = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                currentProfile.getId(), startDate, endDate, keyword, sort);
        return filteredExpenseList.stream().map(this::toDTO).toList();
    }

    //Notification
    public List<ExpenseDTO> getExpenseForUserOnDate(Long profileId ,LocalDate date){
        List<Expense> list = expenseRepository.findByProfileIdAndDate(profileId, date);
        return list.stream().map(this::toDTO).toList();
    }

    private Expense toEntity(ExpenseDTO expenseDTO, ProfileEntity profile, Category category){
        return Expense.builder()
                .name(expenseDTO.getName())
                .icon(expenseDTO.getIcon())
                .amount(expenseDTO.getAmount())
                .date(expenseDTO.getDate())
                .profile(profile)
                .category(category)
                .build();

    }

    private ExpenseDTO toDTO(Expense entity){
        return ExpenseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .icon(entity.getIcon())
                .categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null)
                .categoryName(entity.getCategory()!= null ? entity.getName() : "N?A")
                .amount(entity.getAmount())
                .date(entity.getDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
