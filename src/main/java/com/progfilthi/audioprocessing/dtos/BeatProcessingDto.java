package com.progfilthi.audioprocessing.dtos;

public record BeatProcessingDto(
        Long BeatId,
        String originalPath,
        String originalFileName,
        String title) {
}
