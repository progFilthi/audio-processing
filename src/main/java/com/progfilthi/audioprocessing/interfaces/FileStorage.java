package com.progfilthi.audioprocessing.interfaces;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

/**
 * Interface Segregation Principle: Clean storage abstraction
 * Open/Closed Principle: Easy to add S3Storage, AzureStorage implementations
 */
public interface FileStorage {

    /**
     * Store a file from an input stream
     * @param inputStream source data
     * @param fileName target filename
     * @param directory target directory
     * @return absolute path to stored file
     */
    String store(InputStream inputStream, String fileName, String directory) throws IOException;

    /**
     * Check if a file exists
     */
    boolean exists(String filePath);

    /**
     * Delete a file
     */
    void delete(String filePath) throws IOException;

    /**
     * Get file path as Path object
     */
    Path getPath(String filePath);
}