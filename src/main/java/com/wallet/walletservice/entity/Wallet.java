package com.wallet.walletservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "wallets")
@Data // Ye annotation automatically saare Getter, Setter, aur toString bana degi
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_name")
    private String userName;
    @Column(name = "mobile_number", unique = true) // Unique rakhein taaki ek number se ek hi wallet ho
    private String mobileNumber;

    @Column(name = "balance")
    private BigDecimal balance;
}