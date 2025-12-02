package com.fsk.transfer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@Slf4j
public class AccountService {

    /**
     * Para transferini gerçekleştirir
     * 
     * @param fromAccount Gönderen hesap numarası
     * @param toAccount Alıcı hesap numarası
     * @param amount Transfer tutarı
     */
    @Transactional
    public void executeTransfer(String fromAccount, String toAccount, BigDecimal amount) {
        // Gerçek hayat senaryosunda:
        // 1. Gönderen hesabı bul -> Bakiye düş
        // 2. Alıcı hesabı bul -> Bakiye ekle
        // Biz şimdilik simüle ediyoruz:

        log.info("--- TRANSFER BAŞLADI ---");
        log.info("{} hesabından {} hesabına {} TL gönderiliyor...", fromAccount, toAccount, amount);

        // Simüle edilmiş bir gecikme (Transaction süresi)
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("--- TRANSFER TAMAMLANDI ---");
    }

}

