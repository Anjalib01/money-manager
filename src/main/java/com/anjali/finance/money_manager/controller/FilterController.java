package com.anjali.finance.money_manager.controller;

import com.anjali.finance.money_manager.dto.ExpenseDTO;
import com.anjali.finance.money_manager.dto.FilterDTO;
import com.anjali.finance.money_manager.dto.IncomeDTO;
import com.anjali.finance.money_manager.service.ExpenseService;
import com.anjali.finance.money_manager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/filter")
public class FilterController {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<?> filterTransaction(@RequestBody FilterDTO filterDTO){
        if ("income".equals(filterDTO.getType())){
            List<IncomeDTO> incomes = incomeService.filterIncome(filterDTO);
            return ResponseEntity.status(HttpStatus.OK).body(incomes);
        } else if ("expense".equalsIgnoreCase(filterDTO.getType())) {
            List<ExpenseDTO> expense = expenseService.filterExpenses(filterDTO);
            return ResponseEntity.status(HttpStatus.OK).body(expense);
        }else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid type. Must be 'income' or 'expense'");
        }

    }
}
