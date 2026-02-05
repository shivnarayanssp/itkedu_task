package dev.shiv4u.itkedu.dtos;

import dev.shiv4u.itkedu.models.OperationType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
@Getter
@Setter
public class WalletResponseDto {
    private UUID userId;
    private BigDecimal amount;
    private String operationType;
    public String message;
}
