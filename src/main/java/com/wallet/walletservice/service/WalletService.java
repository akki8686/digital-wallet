package com.wallet.walletservice.service;

import com.wallet.walletservice.entity.Wallet;
import com.wallet.walletservice.entity.Transaction;
import com.wallet.walletservice.repository.WalletRepository;
import com.wallet.walletservice.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // 1. Naya wallet banane ke liye (Mobile Number ke saath)
    public Wallet createWallet(String name, BigDecimal initialBalance, String mobileNumber) {
        Wallet wallet = new Wallet();
        wallet.setUserName(name);
        wallet.setBalance(initialBalance);
        wallet.setMobileNumber(mobileNumber); // Mobile number set karna zaroori hai
        return walletRepository.save(wallet);
    }

    // 2. Money Transfer Logic (Mobile to Mobile)
    @Transactional
    public String transferMoney(String fromMobile, String toMobile, BigDecimal amount) {
        // 1. Mobile Number se Sender ko dhoondho
        Wallet sender = walletRepository.findByMobileNumber(fromMobile)
                .orElseThrow(() -> new RuntimeException("Sender not found with mobile: " + fromMobile));

        // 2. Mobile Number se Receiver ko dhoondho
        Wallet receiver = walletRepository.findByMobileNumber(toMobile)
                .orElseThrow(() -> new RuntimeException("Receiver not found with mobile: " + toMobile));

        // 3. Balance Check
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient Balance!");
        }

        // 4. Paisa kaatna aur jodna (Atomicity)
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        // 5. Database update
        walletRepository.save(sender);
        walletRepository.save(receiver);

        // 6. Transaction record save karo (Audit Trail / Durability)
        Transaction record = new Transaction();
        record.setSenderWalletId(sender.getId());
        record.setReceiverWalletId(receiver.getId());
        record.setAmount(amount);
        record.setTimestamp(LocalDateTime.now());
        record.setStatus("SUCCESS");
        transactionRepository.save(record);

        return "Transfer Successful! Rs." + amount + " sent from " + fromMobile + " to " + toMobile;
    }

    // 3. Ye method Controller ke error ko fix karega
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Saare wallets fetch karne ka logic
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    // PUT Logic
    public Wallet updateWallet(Long id, Wallet details) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setUserName(details.getUserName());
        return walletRepository.save(wallet);
    }

    // PATCH Logic
    public Wallet updateBalance(Long id, java.math.BigDecimal amount) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setBalance(amount);
        return walletRepository.save(wallet);
    }

    // DELETE Logic
    public void deleteWallet(Long id) {
        walletRepository.deleteById(id);
    }
    // Ek specific ID se wallet dhoondne ka logic
    public Wallet getWalletById(Long id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet with ID " + id + " not found"));
    }
}
