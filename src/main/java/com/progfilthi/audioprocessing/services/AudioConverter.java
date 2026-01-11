package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.interfaces.ConversionStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;

@Component
@RequiredArgsConstructor
@Slf4j
public class AudioConverter {

    public String convert(Path sourcePath, Path outputDirectory, String baseFileName,
                          ConversionStrategy strategy) throws IOException, InterruptedException {
        return strategy.convert(sourcePath, outputDirectory, baseFileName);
    }
}
