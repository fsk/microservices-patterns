package com.fsk.transfer.repository;

import com.fsk.transfer.entity.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.List;

public interface InboxEventRepository extends JpaRepository<InboxEvent, String> {

    // Scheduler'ın "PENDING" (Bekleyen) mesajları bulması için gerekli metod
    // SQL Karşılığı: SELECT * FROM inbox_events WHERE status = ?
    List<InboxEvent> findByStatus(String status);

    // FOR UPDATE SKIP LOCKED ile işlenmemiş mesajları kilitleyerek çekme
    // Bu sayede birden fazla instance aynı satırı işlemez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM InboxEvent e WHERE e.status = :status ORDER BY e.receivedAt ASC")
    List<InboxEvent> findPendingMessagesWithLock(String status);

}

