package dev.shiv4u.itkedu.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorResponseDto {
    private String message;
    private int status;
    private long timestamp;
}

