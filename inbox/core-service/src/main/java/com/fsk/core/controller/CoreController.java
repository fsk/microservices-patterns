package com.fsk.core.controller;

import com.fsk.core.service.TransferProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/core")
@RequiredArgsConstructor
public class CoreController {

    private final TransferProducer transferProducer;

    /**
     * Transfer emri göndermek için REST endpoint
     * 
     * Örnek: POST http://localhost:8080/api/core/send?from=TR1234&to=TR5678&amount=100.50
     * 
     * @param from Gönderen hesap numarası
     * @param to Alıcı hesap numarası
     * @param amount Transfer tutarı
     * @return Başarı mesajı
     */
    @PostMapping("/send")
    public String sendTransfer(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam BigDecimal amount) {

        transferProducer.sendTransfer(from, to, amount);
        return "Transfer emri RabbitMQ'ya iletildi!";
    }

}

