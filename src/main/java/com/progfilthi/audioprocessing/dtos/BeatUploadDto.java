package com.progfilthi.audioprocessing.dtos;

import org.springframework.web.multipart.MultipartFile;

public record BeatUploadDto(
        MultipartFile file
) {
}
