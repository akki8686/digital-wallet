package com.wallet.walletservice.controller;

import com.wallet.walletservice.entity.Wallet;
import com.wallet.walletservice.entity.Transaction;
import com.wallet.walletservice.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    @Autowired
    private WalletService walletService;


    @PostMapping("/transfer")
    public String transfer(@RequestParam String fromMobile, @RequestParam String toMobile, @RequestParam BigDecimal amount) {
        return walletService.transferMoney(fromMobile, toMobile, amount);
    }

    @GetMapping("/transactions")
    public List<Transaction> getAllTransactions() {
        return walletService.getAllTransactions();
    }

    @GetMapping("/all")
    public List<Wallet> getAllWallets() {
        return walletService.getAllWallets();
    }

    // 1. PUT: Pura Wallet update karne ke liye (e.g. Name change)
    @PutMapping("/update/{id}")
    public Wallet updateWallet(@PathVariable Long id, @RequestBody Wallet walletDetails) {
        return walletService.updateWallet(id, walletDetails);
    }

    // 2. PATCH: Sirf Balance update karne ke liye (Partial update)
    @PatchMapping("/update-balance/{id}")
    public Wallet updateBalance(@PathVariable Long id, @RequestParam java.math.BigDecimal amount) {
        return walletService.updateBalance(id, amount);
    }

    // 3. DELETE: Wallet delete karne ke liye
    @DeleteMapping("/delete/{id}")
    public String deleteWallet(@PathVariable Long id) {
        walletService.deleteWallet(id);
        return "Wallet with ID " + id + " deleted successfully!";
    }
    @GetMapping("/{id}")
    public Wallet getWalletById(@PathVariable Long id) {
        return walletService.getWalletById(id);
    }
}
