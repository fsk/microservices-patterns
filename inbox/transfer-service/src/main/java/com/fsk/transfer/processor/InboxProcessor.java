package com.fsk.transfer.processor;

import com.fsk.transfer.dto.TransferOrderEvent;
import com.fsk.transfer.entity.InboxEvent;
import com.fsk.transfer.entity.InboxStatus;
import com.fsk.transfer.repository.InboxEventRepository;
import com.fsk.transfer.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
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
     * Runs at fixed intervals and processes PENDING messages
     * fixedDelay: After previous operation, run again after X ms
     */
    @Scheduled(fixedDelayString = "${inbox.processor.delay:1000}")
    public void processInboxEvents() {

        // 1. Fetch pending (PENDING) messages
        // Prevent multiple instances from processing the same row using FOR UPDATE SKIP LOCKED
        List<InboxEvent> pendingEvents = inboxRepository.findPendingMessagesWithLock(InboxStatus.PENDING.name());

        if (!pendingEvents.isEmpty()) {
            log.info("{} pending events found.", pendingEvents.size());
        }

        for (InboxEvent event : pendingEvents) {
            processSingleEvent(event);
        }
    }

    /**
     * Process a single inbox event
     */
    private void processSingleEvent(InboxEvent inboxEvent) {
        try {
            log.info("Processing event ID: {}", inboxEvent.getMessageId());

            // 2. JSON Payload'ı DTO'ya çevir
            TransferOrderEvent transferOrder = objectMapper.readValue(
                inboxEvent.getPayload(),
                TransferOrderEvent.class
            );

            // 3. MAIN PROCESS
            accountService.executeTransfer(transferOrder.getFromAccountNumber(), transferOrder.getToAccountNumber(), transferOrder.getAmount());

            // 4. Update status (PROCESSED)
            inboxEvent.setStatus(InboxStatus.PROCESSED.name());
            inboxRepository.save(inboxEvent);

            log.info("Event successfully processed and closed. ID: {}", inboxEvent.getMessageId());

        } catch (Exception e) {
            log.error("Error processing event: {}", inboxEvent.getMessageId(), e);
            
            // In case of error, set status to FAILED
            inboxEvent.setStatus(InboxStatus.FAILED.name());
            inboxRepository.save(inboxEvent);
            
            // Here we simply log, but in normal cases "RETRY_COUNT" is increased 
            // or DLQ (Dead Letter Queue) is sent.
        }
    }

}

