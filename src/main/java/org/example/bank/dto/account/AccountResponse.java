package org.example.bank.dto.account;


import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountNo,
        String ownerName,
        String currency,
        BigDecimal balance,
        OffsetDateTime createdAt
) {}