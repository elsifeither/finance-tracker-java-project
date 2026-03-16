package com.ivo.financeTracker.controller;

import com.ivo.financeTracker.dto.TransactionRequest;
import com.ivo.financeTracker.entity.Transaction;
import com.ivo.financeTracker.entity.Transaction.TransactionType;
import com.ivo.financeTracker.entity.User;
import com.ivo.financeTracker.service.TransactionService;
import com.ivo.financeTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    // ── GET /transactions ──
    @GetMapping
    public String transactions(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam(required = false) String filter,
                               Model model) {
        User currentUser = userService.getByEmail(userDetails.getUsername());

        List<Transaction> transactions;
        if ("income".equalsIgnoreCase(filter)) {
            transactions = transactionService.getByUserAndType(currentUser, TransactionType.INCOME);
        } else if ("expense".equalsIgnoreCase(filter)) {
            transactions = transactionService.getByUserAndType(currentUser, TransactionType.EXPENSE);
        } else {
            transactions = transactionService.getAllByUser(currentUser);
        }

        BigDecimal totalIncome   = transactionService.getTotalIncomeThisMonth(currentUser);
        BigDecimal totalExpenses = transactionService.getTotalExpensesThisMonth(currentUser);
        BigDecimal balance       = transactionService.getBalance(currentUser);
        String currentMonth      = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));

        model.addAttribute("currentUser",        currentUser);
        model.addAttribute("transactions",       transactions);
        model.addAttribute("transactionRequest", new TransactionRequest());
        model.addAttribute("totalIncome",        totalIncome);
        model.addAttribute("totalExpenses",      totalExpenses);
        model.addAttribute("balance",            balance);
        model.addAttribute("filter",             filter);
        model.addAttribute("currentMonth",       currentMonth);

        return "transactions";
    }

    // ── POST /transactions (add) ──
    @PostMapping
    public String add(@Valid @ModelAttribute("transactionRequest") TransactionRequest request,
                      BindingResult result,
                      @AuthenticationPrincipal UserDetails userDetails,
                      Model model) {
        if (result.hasErrors()) {
            User currentUser = userService.getByEmail(userDetails.getUsername());
            model.addAttribute("currentUser",   currentUser);
            model.addAttribute("transactions",  transactionService.getAllByUser(currentUser));
            model.addAttribute("totalIncome",   transactionService.getTotalIncomeThisMonth(currentUser));
            model.addAttribute("totalExpenses", transactionService.getTotalExpensesThisMonth(currentUser));
            model.addAttribute("balance",       transactionService.getBalance(currentUser));
            model.addAttribute("currentMonth",  LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            return "transactions";
        }

        User currentUser = userService.getByEmail(userDetails.getUsername());
        transactionService.add(request, currentUser);
        return "redirect:/transactions";
    }

    // ── POST /transactions/{id}/delete ──
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        transactionService.delete(id);
        return "redirect:/transactions";
    }

    // ── GET /transactions/{id}/edit ──
    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        User currentUser = userService.getByEmail(userDetails.getUsername());

        Transaction transaction = transactionService.getAllByUser(currentUser)
                .stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Map Transaction entity → TransactionRequest DTO
        TransactionRequest request = new TransactionRequest();
        request.setAmount(transaction.getAmount());
        request.setDate(transaction.getDate());
        request.setType(transaction.getType());
        request.setCategory(transaction.getCategory());

        model.addAttribute("currentUser",        currentUser);
        model.addAttribute("transactionRequest", request);
        model.addAttribute("transactionId",      id);

        return "edit";
    }

    // ── POST /transactions/{id}/edit ──
    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("transactionRequest") TransactionRequest request,
                       BindingResult result,
                       @AuthenticationPrincipal UserDetails userDetails,
                       Model model) {
        if (result.hasErrors()) {
            User currentUser = userService.getByEmail(userDetails.getUsername());
            model.addAttribute("currentUser",        currentUser);
            model.addAttribute("transactionRequest", request);
            model.addAttribute("transactionId",      id);
            return "edit";
        }
        transactionService.update(id, request);
        return "redirect:/transactions";
    }
}
