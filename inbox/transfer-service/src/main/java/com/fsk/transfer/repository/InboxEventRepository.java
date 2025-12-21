package com.fsk.transfer.repository;

import com.fsk.transfer.entity.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.List;

public interface InboxEventRepository extends JpaRepository<InboxEvent, String> {

    // Scheduler's "PENDING" (Pending) messages finding required method
    // SQL Equivalent: SELECT * FROM inbox_events WHERE status = ?
    List<InboxEvent> findByStatus(String status);

    // Fetch pending (PENDING) messages using FOR UPDATE SKIP LOCKED
    // Prevent multiple instances from processing the same row using FOR UPDATE SKIP LOCKED
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM InboxEvent e WHERE e.status = :status ORDER BY e.receivedAt ASC")
    List<InboxEvent> findPendingMessagesWithLock(String status);

}

