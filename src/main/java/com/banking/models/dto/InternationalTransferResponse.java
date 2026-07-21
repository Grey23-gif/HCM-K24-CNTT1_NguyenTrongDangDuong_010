package com.banking.models.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalTransferResponse {
    private String transactionId;
    private BigDecimal amountUSD;
    private String status; // "SUCCESS"
}
