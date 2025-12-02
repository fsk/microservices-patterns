package com.fsk.transfer.processor;

import com.fsk.transfer.dto.TransferOrderEvent;
import com.fsk.transfer.entity.InboxEvent;
import com.fsk.transfer.entity.InboxStatus;
import com.fsk.transfer.repository.InboxEventRepository;
import com.fsk.transfer.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InboxProcessor {

    private final InboxEventRepository inboxRepository;
    private final AccountService accountService;
    private final ObjectMapper objectMapper;

    @Value("${inbox.processor.delay:1000}")
    private long processorDelay;

    /**
     * Her belirli aralıklarla çalışır ve PENDING durumundaki mesajları işler
     * fixedDelay: Önceki işlem bitince X ms sonra tekrar çalışır
     */
    @Scheduled(fixedDelayString = "${inbox.processor.delay:1000}")
    public void processInboxEvents() {

        // 1. Bekleyen (PENDING) mesajları çek
        // FOR UPDATE SKIP LOCKED kullanarak birden fazla instance'ın aynı satırı işlemesini önler
        List<InboxEvent> pendingEvents = inboxRepository.findPendingMessagesWithLock(
            InboxStatus.PENDING.name()
        );

        if (!pendingEvents.isEmpty()) {
            log.info("{} adet bekleyen işlem bulundu.", pendingEvents.size());
        }

        for (InboxEvent event : pendingEvents) {
            processSingleEvent(event);
        }
    }

    /**
     * Tek bir inbox event'ini işler
     */
    private void processSingleEvent(InboxEvent inboxEvent) {
        try {
            log.info("Event işleniyor ID: {}", inboxEvent.getMessageId());

            // 2. JSON Payload'ı DTO'ya çevir
            TransferOrderEvent transferOrder = objectMapper.readValue(
                inboxEvent.getPayload(),
                TransferOrderEvent.class
            );

            // 3. ASIL İŞİ YAP
            accountService.executeTransfer(
                transferOrder.getFromAccountNumber(),
                transferOrder.getToAccountNumber(),
                transferOrder.getAmount()
            );

            // 4. Durumu Güncelle (PROCESSED)
            inboxEvent.setStatus(InboxStatus.PROCESSED.name());
            inboxRepository.save(inboxEvent);

            log.info("Event başarıyla işlendi ve kapatıldı. ID: {}", inboxEvent.getMessageId());

        } catch (Exception e) {
            log.error("Event işlenirken hata oluştu: {}", inboxEvent.getMessageId(), e);
            
            // Hata durumunda status'ü FAILED yap
            inboxEvent.setStatus(InboxStatus.FAILED.name());
            inboxRepository.save(inboxEvent);
            
            // Burada basitçe logluyoruz ama normalde "RETRY_COUNT" artırılır 
            // veya DLQ (Dead Letter Queue) gönderilir.
        }
    }

}

