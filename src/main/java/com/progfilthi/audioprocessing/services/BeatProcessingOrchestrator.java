package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatMetadataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeatProcessingOrchestrator {

    private final BeatDomainService beatDomainService;
    private final MetadataExtractor metadataExtractor;
    private final AudioConverter audioConverter;
    private final HighQualityMp3Strategy hqMp3Strategy;
    private final HighQualityWavStrategy hqWavStrategy;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final String PROCESSED_DIR = "processed";

    @Transactional
    public void process(Long beatId, String originalPath, String originalFileName) {
        log.info("Starting processing for beat ID: {}", beatId);
        try {
            // 1. Extract metadata
            Path sourcePath = Paths.get(originalPath);
            BeatMetadataDto metadata = metadataExtractor.extractMetadata(sourcePath);
            log.info("Metadata extracted for beat {}: {}", beatId, metadata);

            // 2. Create output directory
            Path outputDir = createOutputDirectory(beatId);

            // 3. Get base filename
            String baseName = extractBaseName(originalFileName);

            // 4. Generate Tagged MP3
            String taggedPath = audioConverter.convert(
                    sourcePath, outputDir, baseName,
                    new TaggedMp3Strategy(baseName)
            );

            // 5. Generate HQ MP3
            String hqMp3Path = audioConverter.convert(
                    sourcePath, outputDir, baseName,
                    hqMp3Strategy
            );

            // 6. Generate HQ WAV
            String hqWavPath = audioConverter.convert(
                    sourcePath, outputDir, baseName,
                    hqWavStrategy
            );

            // 7. Domain update
            beatDomainService.completeProcessing(
                    beatId, metadata, taggedPath, hqMp3Path, hqWavPath
            );

            log.info("Beat {} processed successfully", beatId);
        } catch (Exception e) {
            log.error("Processing failed for beat {}", beatId, e);
            beatDomainService.markAsFailed(beatId, e.getMessage());
            throw new RuntimeException("Processing failed", e);
        }
    }

    private Path createOutputDirectory(Long beatId) throws Exception {
        Path outputDir = Paths.get(uploadDir, PROCESSED_DIR, String.valueOf(beatId));
        Files.createDirectories(outputDir);
        return outputDir;
    }

    private String extractBaseName(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
    }
}