package com.anjali.finance.money_manager.service;

import com.anjali.finance.money_manager.dto.ExpenseDTO;
import com.anjali.finance.money_manager.dto.FilterDTO;
import com.anjali.finance.money_manager.dto.IncomeDTO;
import com.anjali.finance.money_manager.entity.Category;
import com.anjali.finance.money_manager.entity.Expense;
import com.anjali.finance.money_manager.entity.Income;
import com.anjali.finance.money_manager.entity.ProfileEntity;
import com.anjali.finance.money_manager.repo.CategoryRepository;
import com.anjali.finance.money_manager.repo.IncomeRepository;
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
public class IncomeService {

    private final CategoryService categoryService;
    private final IncomeRepository incomeRepository;
    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    public IncomeDTO addIncome(IncomeDTO incomeDTO){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        Category category = categoryRepository.findByIdAndProfileId(incomeDTO.getCategoryId(), currentProfile.getId())
                .orElseThrow(()-> new RuntimeException("Category not found"));

        Income income = toEntity(incomeDTO, currentProfile, category);
        income = incomeRepository.save(income);

        log.info("Income added id={} for profileId={}", income.getId(), currentProfile.getId());

        return toDTO(income);
    }

    public List<IncomeDTO> getCurrentMonthExpenseForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        List<Income> list = incomeRepository.findByProfileIdAndDateBetween(
                currentProfile.getId(), startDate, endDate
        );

        log.info("Fetched {} income records for profileId={}", list.size(), currentProfile.getId());

        return list.stream().map(this::toDTO).toList();
    }

    public void deleteIncome(Long incomeId){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(()->new RuntimeException("Income not found"));

        if(!income.getProfile().getId().equals(currentProfile.getId())){
            throw  new RuntimeException("Unauthorize to delete this expense");
        }

        incomeRepository.delete(income);
        log.info("Deleted income id={} for profileId={}", incomeId, currentProfile.getId());
    }

    public List<IncomeDTO> getLatest5ExpensesForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        List<Income> topExpenseList = incomeRepository.findTop5ByProfileIdOrderByDateDesc(currentProfile.getId());
        return topExpenseList.stream().map(this::toDTO).toList();
    }

    public BigDecimal getTotalIncomeForCurrentUser(){
        ProfileEntity currentProfile = profileService.getCurrentProfile();
        BigDecimal totalExpenseByProfileId = incomeRepository.findTotalExpenseByProfileId(currentProfile.getId());
        return totalExpenseByProfileId != null ? totalExpenseByProfileId : BigDecimal.ZERO;
    }

    public List<IncomeDTO> filterIncome(FilterDTO filterDTO){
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
        List<Income> filteredIncomeList = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
                currentProfile.getId(), startDate, endDate, keyword, sort);

        return filteredIncomeList.stream().map(this::toDTO).toList();
    }

    private Income toEntity(IncomeDTO incomeDTO, ProfileEntity profile, Category category){
        return Income.builder()
                .name(incomeDTO.getName())
                .icon(incomeDTO.getIcon())
                .amount(incomeDTO.getAmount())
                .date(incomeDTO.getDate())
                .profile(profile)
                .category(category)
                .build();

    }

    private IncomeDTO toDTO(Income entity){
        return IncomeDTO.builder()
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
