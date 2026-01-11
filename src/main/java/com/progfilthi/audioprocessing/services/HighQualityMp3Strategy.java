package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.interfaces.ConversionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;

/**
 * Strategy for creating high-quality MP3
 * - Loudness normalization (EBU R128)
 * - 48kHz sample rate
 * - 320kbps CBR
 */
@Component
@Slf4j
public class HighQualityMp3Strategy implements ConversionStrategy {

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    @Override
    public String convert(Path sourcePath, Path outputDirectory, String baseFileName)
            throws IOException, InterruptedException {

        String outputFileName = "hq.mp3";
        Path outputPath = outputDirectory.resolve(outputFileName);

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-i", sourcePath.toString(),
                "-vn",
                "-af", "loudnorm=I=-16:TP=-1.5:LRA=11", // Loudness normalization
                "-ar", "48000", // 48kHz
                "-ac", "2",
                "-b:a", "320k",
                "-y",
                outputPath.toString()
        );

        executeFFmpeg(pb);
        log.info("Created HQ MP3: {}", outputPath);

        return outputPath.toString();
    }

    @Override
    public String getStrategyName() {
        return "High-Quality MP3";
    }

    private void executeFFmpeg(ProcessBuilder pb) throws IOException, InterruptedException {
        TaggedMp3Strategy.redirectError(pb, log);
    }
}