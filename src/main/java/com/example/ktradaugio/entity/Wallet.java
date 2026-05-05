package com.example.ktradaugio.entity;



import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    // Quan hệ 1-N
    @OneToMany(mappedBy = "wallet",
            fetch = FetchType.LAZY,           // Yêu cầu: Lazy loading
            cascade = CascadeType.ALL,        // Xóa dây chuyền
            orphanRemoval = true)
    private List<TransactionHistory> transactions = new ArrayList<>();
}