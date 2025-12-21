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
    private String messageId; // UUID (Unique ID from RabbitMQ - Primary Key)

    @Column(columnDefinition = "TEXT") // JSON data can be long
    private String payload;

    // Message status: PENDING (Pending), PROCESSED (Processed)
    @Column(nullable = false)
    private String status;

    @Column(name = "received_at")
    private LocalDateTime receivedAt; // When it was received?

    @Version
    @Column(name = "version")
    private Integer version = 0; // For Optimistic Locking

    @Column(name = "created_at")
    private LocalDateTime createdAt; // Creation time

}

