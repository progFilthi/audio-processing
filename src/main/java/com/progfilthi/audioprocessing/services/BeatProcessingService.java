package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatMetadataDto;
import com.progfilthi.audioprocessing.dtos.BeatProcessingMessage;
import com.progfilthi.audioprocessing.enums.BeatStatus;
import com.progfilthi.audioprocessing.models.Beat;
import com.progfilthi.audioprocessing.repositories.BeatUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeatProcessingService {

    private final BeatUploadRepository beatUploadRepository;
    private final MetadataExtractor metadataExtractor;

    @Value("${app.processed.dir}")
    private String processedDir;

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    @RabbitListener(queues = "${rabbitmq.queue.beat-processing}")
    public void processBeat(BeatProcessingMessage message) {
        log.info("Received processing message for beat ID: {}", message.getBeatId());

        Beat beat = beatUploadRepository.findById(message.getBeatId())
                .orElseThrow(() -> new RuntimeException("Beat not found: " + message.getBeatId()));

        try {
            beat.setBeatStatus(BeatStatus.PROCESSING);
            beat.setProcessingStartedAt(LocalDateTime.now());
            beatUploadRepository.save(beat);

            Path outputDir = Paths.get(processedDir, String.valueOf(beat.getId()));
            Files.createDirectories(outputDir);

            // Use MetadataExtractor
            BeatMetadataDto metadata = metadataExtractor.extractMetadata(Path.of(beat.getFilePath()));
            if (metadata.durationInSeconds() != null) {
                beat.setDurationSeconds(metadata.durationInSeconds().doubleValue());
            }
            beat.setFormat(metadata.format());
            beat.setBpm(metadata.bpm());

            String taggedPath = generateTaggedVersion(beat, outputDir);
            beat.setTaggedFilePath(taggedPath);

            String hqPath = generateHighQualityVersion(beat, outputDir);
            beat.setHqFilePath(hqPath);

            beat.setBeatStatus(BeatStatus.COMPLETED);
            beat.setProcessingCompletedAt(LocalDateTime.now());
            log.info("Successfully processed beat ID: {}", beat.getId());

        } catch (Exception e) {
            log.error("Error processing beat ID: {}", beat.getId(), e);
            beat.setBeatStatus(BeatStatus.FAILED);
            beat.setErrorMessage(e.getMessage());
        } finally {
            beatUploadRepository.save(beat);
        }
    }
    private String generateTaggedVersion(Beat beat, Path outputDir)
            throws IOException, InterruptedException {

        String outputFileName = "tagged_" + beat.getOriginalFileName();
        Path outputPath = outputDir.resolve(outputFileName);

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-i", beat.getFilePath(),
                "-metadata", "title=" + beat.getTitle(),
                "-metadata", "artist=Unknown",
                "-codec:a", "copy",
                "-y",
                outputPath.toString()
        );

        executeFFmpegCommand(pb, "tagged version");
        log.info("Generated tagged version at: {}", outputPath);

        return outputPath.toString();
    }

    private String generateHighQualityVersion(Beat beat, Path outputDir)
            throws IOException, InterruptedException {

        String outputFileName = "hq_" + beat.getOriginalFileName();
        Path outputPath = outputDir.resolve(outputFileName);

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-i", beat.getFilePath(),
                "-af", "loudnorm=I=-16:TP=-1.5:LRA=11",
                "-ar", "48000",
                "-b:a", "320k",
                "-y",
                outputPath.toString()
        );

        executeFFmpegCommand(pb, "high-quality version");
        log.info("Generated high-quality version at: {}", outputPath);

        return outputPath.toString();
    }

    private void executeFFmpegCommand(ProcessBuilder pb, String versionType)
            throws IOException, InterruptedException {

        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            reader.lines().forEach(line -> log.debug("FFmpeg [{}]: {}", versionType, line));
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("FFmpeg failed for " + versionType + " with exit code: " + exitCode);
        }
    }
}