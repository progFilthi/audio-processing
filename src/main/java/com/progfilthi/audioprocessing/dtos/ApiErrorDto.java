package com.progfilthi.audioprocessing.dtos;

import java.time.LocalDateTime;

public record ApiErrorDto(
        String message,
        int status,
        String path,
        LocalDateTime timestamp
) {
}
