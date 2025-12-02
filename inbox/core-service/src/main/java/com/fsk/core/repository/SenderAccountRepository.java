package com.fsk.core.repository;

import com.fsk.core.entity.SenderAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SenderAccountRepository extends JpaRepository<SenderAccount, UUID> {

    // Hesap numarasına göre arama yapmak için (Örn: "TR1234...")
    Optional<SenderAccount> findByAccountNumber(String accountNumber);

}

