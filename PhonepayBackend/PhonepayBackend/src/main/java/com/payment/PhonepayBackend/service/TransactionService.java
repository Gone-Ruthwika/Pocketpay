package com.payment.PhonepayBackend.service;

import com.payment.PhonepayBackend.dto.*;
import com.payment.PhonepayBackend.model.*;
import com.payment.PhonepayBackend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public String sendMoney(SendMoneyRequest request) {

        User sender = userRepository.findByUpiId(request.getSenderUpi())
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        User receiver = userRepository.findByUpiId(request.getReceiverUpi())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        if (!sender.getPin().equals(request.getPin())) {
            throw new RuntimeException("Invalid PIN");
        }

        Wallet senderWallet = walletRepository.findByUser(sender)
                .orElseThrow(() -> new RuntimeException("Sender wallet not found"));

        Wallet receiverWallet = walletRepository.findByUser(receiver)
                .orElseThrow(() -> new RuntimeException("Receiver wallet not found"));

        if (senderWallet.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }

        senderWallet.setBalance(senderWallet.getBalance() - request.getAmount());
        receiverWallet.setBalance(receiverWallet.getBalance() + request.getAmount());

        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);

        Transaction transaction = Transaction.builder()
                .senderUpi(sender.getUpiId())
                .senderName(sender.getName())
                .receiverUpi(receiver.getUpiId())
                .receiverName(receiver.getName())
                .amount(request.getAmount())
                .transactionDate(LocalDateTime.now())
                .status("SUCCESS")
                .build();

        transactionRepository.save(transaction);

        return "Money sent successfully";
    }

    public List<TransactionHistory> getTransactionHistory(String upiId) {

        List<Transaction> transactions =
                transactionRepository.findBySenderUpiOrReceiverUpi(upiId, upiId);

        List<TransactionHistory> historyList = new ArrayList<>();

        for (Transaction t : transactions) {

            TransactionHistory history = new TransactionHistory();

            history.setSenderName(t.getSenderName());
            history.setReceiverName(t.getReceiverName());
            history.setAmount(t.getAmount());
            history.setStatus(t.getStatus());
            history.setTransactionDate(t.getTransactionDate());

            historyList.add(history);
        }

        return historyList;
    }
}