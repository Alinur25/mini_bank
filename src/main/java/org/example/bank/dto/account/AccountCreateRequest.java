package org.example.bank.dto.account;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AccountCreateRequest(
        @NotBlank @Size(min = 2, max = 80) String ownerName,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal initialBalance
) {}