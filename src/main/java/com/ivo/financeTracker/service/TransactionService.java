package com.ivo.financeTracker.service;

import com.ivo.financeTracker.dto.TransactionRequest;
import com.ivo.financeTracker.entity.Transaction;
import com.ivo.financeTracker.entity.Transaction.TransactionType;
import com.ivo.financeTracker.entity.User;
import com.ivo.financeTracker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public void add(TransactionRequest request, User user) {
        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .date(request.getDate())
                .type(request.getType())
                .category(request.getCategory())
                .user(user)
                .build();
        transactionRepository.save(transaction);
    }

    public void delete(Long id) {
        transactionRepository.deleteById(id);
    }

    public void update(Long id, TransactionRequest request) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setAmount(request.getAmount());
        transaction.setDate(request.getDate());
        transaction.setType(request.getType());
        transaction.setCategory(request.getCategory());
        transactionRepository.save(transaction);
    }

    public List<Transaction> getAllByUser(User user) {
        return transactionRepository.findByUserOrderByDateDesc(user);
    }

    public List<Transaction> getByUserAndType(User user, TransactionType type) {
        return transactionRepository.findByUserAndTypeOrderByDateDesc(user, type);
    }

    public List<Transaction> getTodayByUser(User user) {
        return transactionRepository.findByUserAndDateOrderByDateDesc(user, LocalDate.now());
    }

    public List<Transaction> getByUserAndDateRange(User user, LocalDate from, LocalDate to) {
        return transactionRepository.findByUserAndDateBetweenOrderByDateDesc(user, from, to);
    }

    public List<Transaction> getByUserAndTypeAndDateRange(User user, TransactionType type, LocalDate from, LocalDate to) {
        return transactionRepository.findByUserAndTypeAndDateBetweenOrderByDateDesc(user, type, from, to);
    }

    public BigDecimal getTotalIncomeThisMonth(User user) {
        return transactionRepository.sumIncomeThisMonth(user);
    }

    public BigDecimal getTotalExpensesThisMonth(User user) {
        return transactionRepository.sumExpensesThisMonth(user);
    }

    public BigDecimal getBalance(User user) {
        return getTotalIncomeThisMonth(user).subtract(getTotalExpensesThisMonth(user));
    }
}
