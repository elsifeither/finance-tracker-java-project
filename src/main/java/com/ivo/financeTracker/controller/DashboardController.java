package com.ivo.financeTracker.controller;

import com.ivo.financeTracker.entity.Transaction;
import com.ivo.financeTracker.entity.User;
import com.ivo.financeTracker.service.TransactionService;
import com.ivo.financeTracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final TransactionService transactionService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.getByEmail(userDetails.getUsername());

        BigDecimal totalIncome   = transactionService.getTotalIncomeThisMonth(currentUser);
        BigDecimal totalExpenses = transactionService.getTotalExpensesThisMonth(currentUser);
        BigDecimal balance       = transactionService.getBalance(currentUser);
        List<Transaction> todayTransactions = transactionService.getTodayByUser(currentUser);

        // Calculate spent percent safely (avoid division by zero)
        int spentPercent = 0;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            spentPercent = totalExpenses
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalIncome, 0, RoundingMode.HALF_UP)
                    .intValue();
            if (spentPercent > 100) spentPercent = 100;
        }

        // Pre-format dates for Thymeleaf
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        String today        = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd"));

        model.addAttribute("currentUser",       currentUser);
        model.addAttribute("totalIncome",       totalIncome);
        model.addAttribute("totalExpenses",     totalExpenses);
        model.addAttribute("balance",           balance);
        model.addAttribute("spentPercent",      spentPercent);
        model.addAttribute("currentMonth",      currentMonth);
        model.addAttribute("today",             today);
        model.addAttribute("todayTransactions", todayTransactions);

        return "dashboard";
    }
}
