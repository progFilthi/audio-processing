package com.progfilthi.audioprocessing.interfaces;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Strategy Pattern: Different conversion strategies can be implemented
 * Open/Closed: New strategies can be added without modifying existing code
 */
public interface ConversionStrategy {

    /**
     * Convert audio file according to strategy
     * @param sourcePath input file path
     * @param outputDirectory output directory
     * @param baseFileName base name for output file
     * @return path to converted file
     */
    String convert(Path sourcePath, Path outputDirectory, String baseFileName)
            throws IOException, InterruptedException;

    /**
     * Get strategy name for logging
     */
    String getStrategyName();
}