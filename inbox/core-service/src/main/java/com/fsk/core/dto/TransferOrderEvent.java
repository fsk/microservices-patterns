package com.fsk.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferOrderEvent {

    private String transferId; // ÇOK ÖNEMLİ: Eşsiz UUID
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;

}

