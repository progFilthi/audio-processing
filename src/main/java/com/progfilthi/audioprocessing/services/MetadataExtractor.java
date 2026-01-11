package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatMetadataDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class MetadataExtractor {

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    private static final Pattern DURATION_PATTERN =
            Pattern.compile("Duration: (\\d{2}):(\\d{2}):(\\d{2}\\.\\d{2})");

    private static final Pattern BITRATE_PATTERN =
            Pattern.compile("bitrate: (\\d+ kb/s)");

    private static final Pattern FORMAT_PATTERN =
            Pattern.compile("Audio: ([^,]+)");

    public BeatMetadataDto extractMetadata(Path filePath)
            throws IOException, InterruptedException {

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath, "-i", filePath.toString(),
                "-f", "ffmetadata", "-"
        );

        Process process = pb.start();
        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        int exitCode = process.waitFor();
        if (exitCode > 1) { // FFmpeg returns 1 even on success for metadata extraction
            throw new RuntimeException("FFmpeg metadata extraction failed");
        }

        String metadata = output.toString();

        BigDecimal duration = extractDuration(metadata);
        String format = extractFormat(metadata);
        Integer bpm = extractBpm(filePath); // Separate BPM extraction

        log.info("Extracted metadata - Duration: {}s, Format: {}, BPM: {}",
                duration, format, bpm);

        return new BeatMetadataDto(
                null, // description
                duration,
                bpm,
                format
        );
    }

    private BigDecimal extractDuration(String metadata) {
        Matcher matcher = DURATION_PATTERN.matcher(metadata);
        if (matcher.find()) {
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            double seconds = Double.parseDouble(matcher.group(3));
            double totalSeconds = hours * 3600 + minutes * 60 + seconds;
            return BigDecimal.valueOf(totalSeconds);
        }
        return null;
    }

    private String extractFormat(String metadata) {
        Matcher matcher = FORMAT_PATTERN.matcher(metadata);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "unknown";
    }

    private Integer extractBpm(Path filePath) {
        try {
            // Using aubio or similar library would be better
            // For now, this is a placeholder
            // Real BPM detection requires specialized libraries
            log.warn("BPM detection not yet implemented");
            return null;
        } catch (Exception e) {
            log.error("BPM extraction failed", e);
            return null;
        }
    }
}