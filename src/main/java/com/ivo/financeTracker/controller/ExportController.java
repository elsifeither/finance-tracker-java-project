package com.ivo.financeTracker.controller;

import com.ivo.financeTracker.entity.Transaction;
import com.ivo.financeTracker.entity.Transaction.TransactionType;
import com.ivo.financeTracker.entity.User;
import com.ivo.financeTracker.service.TransactionService;
import com.ivo.financeTracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ExportController {

    private final TransactionService transactionService;
    private final UserService userService;

    @GetMapping("/export")
    public String exportPage(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam(required = false) String from,
                             @RequestParam(required = false) String to,
                             @RequestParam(required = false, defaultValue = "ALL") String type,
                             Model model) {
        User currentUser = userService.getByEmail(userDetails.getUsername());
        List<Transaction> transactions = getFiltered(currentUser, from, to, type);

        model.addAttribute("currentUser",  currentUser);
        model.addAttribute("transactions", transactions);
        model.addAttribute("from",  from);
        model.addAttribute("to",    to);
        model.addAttribute("type",  type);
        return "export";
    }

    @GetMapping("/export/download")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal UserDetails userDetails,
                                           @RequestParam(required = false) String from,
                                           @RequestParam(required = false) String to,
                                           @RequestParam(required = false, defaultValue = "ALL") String type) {
        User currentUser = userService.getByEmail(userDetails.getUsername());
        List<Transaction> transactions = getFiltered(currentUser, from, to, type);
        byte[] csv = buildCsv(transactions);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transactions.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    private byte[] buildCsv(List<Transaction> transactions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Date,Type,Category,Amount\n");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        for (Transaction t : transactions) {
            String sign = t.getType() == TransactionType.INCOME ? "+" : "-";
            sb.append(t.getDate().format(fmt)).append(",")
              .append(t.getType()).append(",")
              .append(t.getCategory()).append(",")
              .append(sign).append(t.getAmount()).append("\n");
        }
        return sb.toString().getBytes();
    }

    private List<Transaction> getFiltered(User user, String from, String to, String type) {
        LocalDate fromDate = (from != null && !from.isEmpty()) ? LocalDate.parse(from) : LocalDate.of(LocalDate.now().getYear(), 1, 1);
        LocalDate toDate   = (to   != null && !to.isEmpty())   ? LocalDate.parse(to)   : LocalDate.now();

        if ("INCOME".equalsIgnoreCase(type)) {
            return transactionService.getByUserAndTypeAndDateRange(user, TransactionType.INCOME, fromDate, toDate);
        } else if ("EXPENSE".equalsIgnoreCase(type)) {
            return transactionService.getByUserAndTypeAndDateRange(user, TransactionType.EXPENSE, fromDate, toDate);
        } else {
            return transactionService.getByUserAndDateRange(user, fromDate, toDate);
        }
    }
}
