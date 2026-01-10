package com.progfilthi.audioprocessing.dtos;

import com.progfilthi.audioprocessing.enums.BeatStatus;

import java.time.LocalDateTime;

public record BeatResponseDto(
        Long id,
        String title,
        String originalFileName,
        BeatStatus beatStatus,
        LocalDateTime createdAt
) {}