package com.fsk.core.service;

import com.fsk.core.config.RabbitMQConfig;
import com.fsk.core.dto.TransferOrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Transfer emrini RabbitMQ'ya gönderir
     * 
     * @param fromAccount Gönderen hesap numarası
     * @param toAccount Alıcı hesap numarası
     * @param amount Transfer tutarı
     */
    public void sendTransfer(String fromAccount, String toAccount, BigDecimal amount) {

        // 1. IDEMPOTENCY KEY OLUŞTURMA (Çok Önemli!)
        // Bu ID, Transfer Service'de "Bu mesajı daha önce işledim mi?" kontrolü için kullanılacak.
        String messageId = UUID.randomUUID().toString();

        // 2. Event Objesini Hazırla
        TransferOrderEvent event = new TransferOrderEvent(
            messageId,
            fromAccount,
            toAccount,
            amount
        );

        // 3. RabbitMQ'ya Fırlat (messageId'yi header'a ekle)
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_NAME,
            RabbitMQConfig.ROUTING_KEY,
            event,
            message -> {
                message.getMessageProperties().setMessageId(messageId);
                return message;
            }
        );

        log.info("Transfer emri gönderildi. ID: {}, From: {}, To: {}, Amount: {}", 
                messageId, fromAccount, toAccount, amount);
    }

}

