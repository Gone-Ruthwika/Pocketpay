package com.payment.PhonepayBackend.repository;

import com.payment.PhonepayBackend.model.Wallet;
import com.payment.PhonepayBackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUser(User user);

}