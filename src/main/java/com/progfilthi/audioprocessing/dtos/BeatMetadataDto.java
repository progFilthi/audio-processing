package com.progfilthi.audioprocessing.dtos;

import java.math.BigDecimal;

public record BeatMetadataDto(
         String description,
         BigDecimal durationInSeconds,
         Integer bpm,
         String format
) {

}