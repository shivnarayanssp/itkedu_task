package dev.shiv4u.itkedu.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
@Getter
@Setter
public class WalletRequestDto {
    private UUID userId;
    private BigDecimal amount;
    private String operationType;
}
