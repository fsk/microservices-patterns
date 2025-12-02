package com.fsk.transfer.listener;

import com.fsk.transfer.config.RabbitMQConfig;
import com.fsk.transfer.entity.InboxEvent;
import com.fsk.transfer.entity.InboxStatus;
import com.fsk.transfer.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransferMessageListener {

    private final InboxEventRepository inboxRepository;

    /**
     * RabbitMQ'dan gelen mesajları dinler ve inbox tablosuna kaydeder
     * Concurrency: 5-10 thread aynı anda kuyruğu tüketebilir
     * 
     * @param payload Mesaj içeriği (JSON string)
     * @param messageId RabbitMQ'dan gelen eşsiz mesaj ID'si (header'dan alınır)
     */
    @RabbitListener(
        queues = RabbitMQConfig.QUEUE_NAME,
        concurrency = "5-10"
    )
    @Transactional // KRİTİK NOKTA: Veritabanı Transaction Başlangıcı
    public void onMessage(String payload, @Header(value = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {
        
        // Eğer messageId yoksa (null ise), payload'dan TransferOrderEvent'i parse edip transferId'yi al
        if (messageId == null || messageId.isEmpty()) {
            try {
                // Payload'dan transferId'yi çıkar (basit JSON parse)
                if (payload != null && payload.contains("\"transferId\"")) {
                    int start = payload.indexOf("\"transferId\"") + 13;
                    int end = payload.indexOf("\"", start);
                    if (end > start) {
                        messageId = payload.substring(start, end);
                    }
                }
            } catch (Exception e) {
                log.warn("MessageId Not Found", e);
            }
            
            // Hala messageId yoksa UUID oluştur
            if (messageId == null || messageId.isEmpty()) {
                messageId = UUID.randomUUID().toString();
                log.warn("MessageId Not Found, New UUID Created: {}", messageId);
            }
        }

        try {
            // 1. Persistence: Mesajı diske (DB) yaz
            InboxEvent inbox = new InboxEvent();
            inbox.setMessageId(messageId);
            inbox.setPayload(payload);
            inbox.setStatus(InboxStatus.PENDING.name());
            inbox.setReceivedAt(LocalDateTime.now());
            inbox.setCreatedAt(LocalDateTime.now());

            inboxRepository.save(inbox);

            // Eğer aynı messageId varsa, DB "DataIntegrityViolationException" fırlatır.
            // Bu sayede Idempotency teknik olarak garanti edilir.

            log.info("Mesaj inbox'a kaydedildi. MessageId: {}", messageId);

        } catch (DataIntegrityViolationException e) {
            // Duplicate mesaj yakalandı
            log.warn("Duplicate message detected: {}. Message ignored.", messageId);
            // Exception yutulur, böylece metod başarıyla biter.
            // Spring otomatik olarak RabbitMQ'ya ACK gönderir.
        } catch (Exception e) {
            log.error("Mesaj kaydedilirken hata oluştu. MessageId: {}", messageId, e);
            // Hata durumunda exception fırlatılır, RabbitMQ mesajı tekrar gönderir
            throw e;
        }

    } // <--- Transaction Commit: Veri diske yazıldı -> RabbitMQ'ya ACK gitti.

}

