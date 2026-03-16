package com.ivo.financeTracker.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionCategory category;

    // Many transactions belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ── Enums ──

    public enum TransactionType {
        INCOME, EXPENSE
    }

    public enum TransactionCategory {
        // Expense categories
        HOUSING, FOOD, TRANSPORT, ENTERTAINMENT, HEALTH, OTHER,
        // Income categories
        SALARY, FREELANCE, INVESTMENT, GIFT
    }
}
