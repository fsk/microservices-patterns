package com.fsk.transfer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@Slf4j
public class AccountService {

    /**
     * Execute transfer
     * 
     * @param fromAccount Sender account number
     * @param toAccount Receiver account number
     * @param amount Transfer amount
     */
    @Transactional
    public void executeTransfer(String fromAccount, String toAccount, BigDecimal amount) {
        // In real life scenario:
        // 1. Find sender account -> Balance decrease
        // 2. Find receiver account -> Balance increase
        // We are simulating it for now:

        log.info("--- TRANSFER STARTED ---");
        log.info("{} account from {} account to {} amount...", fromAccount, toAccount, amount);

        // Simulated delay (Transaction time)
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("--- TRANSFER COMPLETED ---");
    }

}

