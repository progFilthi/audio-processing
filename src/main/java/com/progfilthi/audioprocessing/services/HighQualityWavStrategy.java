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
 * Strategy for creating high-quality WAV
 * - Uncompressed PCM
 * - 48kHz sample rate
 * - 24-bit depth
 * - Loudness normalized
 */
@Component
@Slf4j
public class HighQualityWavStrategy implements ConversionStrategy {

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    @Override
    public String convert(Path sourcePath, Path outputDirectory, String baseFileName)
            throws IOException, InterruptedException {

        String outputFileName = "hq.wav";
        Path outputPath = outputDirectory.resolve(outputFileName);

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-i", sourcePath.toString(),
                "-vn",
                "-af", "loudnorm=I=-16:TP=-1.5:LRA=11",
                "-ar", "48000",
                "-ac", "2",
                "-sample_fmt", "s24", // 24-bit
                "-y",
                outputPath.toString()
        );

        executeFFmpeg(pb);
        log.info("Created HQ WAV: {}", outputPath);

        return outputPath.toString();
    }

    @Override
    public String getStrategyName() {
        return "High-Quality WAV";
    }

    private void executeFFmpeg(ProcessBuilder pb) throws IOException, InterruptedException {
        TaggedMp3Strategy.redirectError(pb, log);
    }
}