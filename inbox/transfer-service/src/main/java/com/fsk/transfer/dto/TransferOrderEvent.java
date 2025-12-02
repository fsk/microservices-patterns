package com.fsk.transfer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferOrderEvent {

    private String transferId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;

}

