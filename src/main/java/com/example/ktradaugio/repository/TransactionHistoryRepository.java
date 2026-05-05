package com.example.ktradaugio.repository;



import com.example.ktradaugio.entity.TransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    // 1. Method Query - Phân trang theo Wallet ID
    Page<TransactionHistory> findByWalletId(Long walletId, Pageable pageable);

    // 2. Custom Query (HQL) - Lọc giao dịch lớn hơn giá trị
    @Query("SELECT t FROM TransactionHistory t " +
            "WHERE t.amount > :amount " +
            "ORDER BY t.transactionDate DESC")
    List<TransactionHistory> findLargeTransactions(@Param("amount") BigDecimal amount);
}