package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.interfaces.ConversionStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaggedMp3Strategy implements ConversionStrategy {

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    private final String title;
    private final String artist;

    public TaggedMp3Strategy() {
        this.title = null;
        this.artist = "Unknown";
    }

    public TaggedMp3Strategy(String title) {
        this.title = title;
        this.artist = "Unknown";
    }

    @Override
    public String convert(Path sourcePath, Path outputDirectory, String baseFileName)
            throws IOException, InterruptedException {

        String outputFileName = "tagged.mp3";
        Path outputPath = outputDirectory.resolve(outputFileName);

        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath,
                "-i", sourcePath.toString(),
                "-vn", // No video
                "-ar", "44100", // Sample rate
                "-ac", "2", // Stereo
                "-b:a", "320k", // Bitrate
                "-metadata", "title=" + (title != null ? title : baseFileName),
                "-metadata", "artist=" + artist,
                "-metadata", "album=Produced Beats",
                "-id3v2_version", "3",
                "-y", // Overwrite
                outputPath.toString()
        );

        executeFFmpeg(pb);
        log.info("Created tagged MP3: {}", outputPath);

        return outputPath.toString();
    }

    @Override
    public String getStrategyName() {
        return "Tagged MP3";
    }

    private void executeFFmpeg(ProcessBuilder pb) throws IOException, InterruptedException {
        redirectError(pb, log);
    }

    static void redirectError(ProcessBuilder pb, Logger log) throws IOException, InterruptedException {
        pb.redirectErrorStream(true);
        Process process = pb.start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            reader.lines().forEach(line -> log.debug("[FFmpeg] {}", line));
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("FFmpeg conversion failed with exit code: " + exitCode);
        }
    }
}