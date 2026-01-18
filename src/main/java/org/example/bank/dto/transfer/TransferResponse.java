package org.example.bank.dto.transfer;

import org.example.bank.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransferResponse(
        UUID id,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        TransferStatus status,
        String comment,
        OffsetDateTime createdAt
) {}