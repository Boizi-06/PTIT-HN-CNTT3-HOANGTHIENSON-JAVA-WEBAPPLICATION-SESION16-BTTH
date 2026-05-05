package com.example.ktradaugio.service;



import com.example.ktradaugio.entity.TransactionHistory;
import com.example.ktradaugio.entity.Wallet;
import com.example.ktradaugio.repository.TransactionHistoryRepository;
import com.example.ktradaugio.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    public WalletService(WalletRepository walletRepository,
                         TransactionHistoryRepository transactionHistoryRepository) {
        this.walletRepository = walletRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
    }

    /**
     * Yêu cầu quan trọng: Transaction nguyên tử
     */
    @Transactional(rollbackFor = Exception.class)   // Mặc định là REQUIRED
    public void transferMoney(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        // Lấy ví A và trừ tiền
        Wallet fromWallet = walletRepository.findById(fromWalletId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví nguồn"));

        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Số dư không đủ");
        }

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        walletRepository.save(fromWallet);

        // ================== GIẢ LẬP LỖI ==================
        if (true) {  // Thay bằng điều kiện thật nếu cần
            throw new RuntimeException("Lỗi hệ thống khi chuyển tiền (giả lập)");
        }
        // ================================================

        // Lấy ví B và cộng tiền
        Wallet toWallet = walletRepository.findById(toWalletId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví đích"));

        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepository.save(toWallet);

        // Ghi biên lai (nên ghi cho cả 2 ví)
        TransactionHistory txFrom = new TransactionHistory();
        txFrom.setAmount(amount.negate()); // âm
        txFrom.setWallet(fromWallet);
        transactionHistoryRepository.save(txFrom);

        TransactionHistory txTo = new TransactionHistory();
        txTo.setAmount(amount);
        txTo.setWallet(toWallet);
        transactionHistoryRepository.save(txTo);
    }

    /**
     * Ghi log hệ thống - Luôn chạy độc lập
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSystemLog(String message) {
        // Giả sử có bảng SystemLog, hoặc bạn có thể ghi vào file/DB riêng
        System.out.println("=== SYSTEM LOG (NEW TRANSACTION) ===: " + message);
        // Code lưu vào DB...
    }
}