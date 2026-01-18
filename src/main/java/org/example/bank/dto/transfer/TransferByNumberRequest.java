package org.example.bank.dto.transfer;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferByNumberRequest(
        @NotBlank String fromNo,
        @NotBlank String toNo,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal amount,
        @Size(max = 255) String comment
) {}