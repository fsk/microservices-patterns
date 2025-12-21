package com.fsk.transfer.listener;

import com.fsk.transfer.config.RabbitMQConfig;
import com.fsk.transfer.entity.InboxEvent;
import com.fsk.transfer.entity.InboxStatus;
import com.fsk.transfer.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransferMessageListener {

    private final InboxEventRepository inboxRepository;

    /**
     * Inbox Pattern – Idempotent Consumer
     *
     * Kurallar:
     * 1. messageId ZORUNLUDUR
     * 2. Aynı messageId ikinci kez işlenmez
     * 3. DB transaction + Rabbit ACK birlikte çalışır
     */
    @RabbitListener(
            queues = RabbitMQConfig.QUEUE_NAME,
            concurrency = "5-10"
    )
    @Transactional
    public void onMessage(String payload, @Header(value = AmqpHeaders.MESSAGE_ID, required = false) String messageId) {

        // messageId is mandatory for Inbox Pattern
        if (messageId == null || messageId.isBlank()) {
            log.error("Message rejected: messageId is mandatory for Inbox Pattern");
            throw new AmqpRejectAndDontRequeueException(
                    "Missing messageId – Inbox Pattern requires stable id"
            );
        }

        try {
            // Create Inbox record
            InboxEvent inboxEvent = new InboxEvent();
            inboxEvent.setMessageId(messageId);
            inboxEvent.setPayload(payload);
            inboxEvent.setStatus(InboxStatus.PENDING.name());
            inboxEvent.setReceivedAt(LocalDateTime.now());
            inboxEvent.setCreatedAt(LocalDateTime.now());

            inboxRepository.save(inboxEvent);

            // If we get here:
            // - messageId unique
            // - transaction successful
            // - ACK automatically sent
            log.info("Inbox event stored successfully. messageId={}", messageId);

        } catch (DataIntegrityViolationException e) {
            // Duplicate message (same messageId)
            log.warn("Duplicate message detected. messageId={} – ignored", messageId);

            // Exception is not thrown, so:
            // ✔ Transaction commit
            // ✔ RabbitMQ ACK sent
        }
        // If there is another exception, Spring will rollback, and ACK will not be sent → retry
    }
}
