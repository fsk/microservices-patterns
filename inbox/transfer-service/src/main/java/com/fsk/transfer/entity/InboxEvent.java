package com.fsk.transfer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "inbox_events")
@Data
public class InboxEvent {

    @Id
    @Column(name = "message_id")
    private String messageId; // UUID (RabbitMQ'dan gelen eşsiz ID - Primary Key)

    @Column(columnDefinition = "TEXT") // JSON verisi uzun olabilir
    private String payload;

    // Mesajın durumu: PENDING (Bekliyor), PROCESSED (İşlendi)
    @Column(nullable = false)
    private String status;

    @Column(name = "received_at")
    private LocalDateTime receivedAt; // Ne zaman geldi?

    @Version
    @Column(name = "version")
    private Integer version = 0; // Optimistic Locking için

    @Column(name = "created_at")
    private LocalDateTime createdAt; // Oluşturulma zamanı

}

