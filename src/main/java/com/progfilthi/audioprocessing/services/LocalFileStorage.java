package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.interfaces.FileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
@RequiredArgsConstructor
@Slf4j
public class LocalFileStorage implements FileStorage {

    @Value("${app.upload.dir}")
    private String baseUploadDir;

    @Override
    public String store(InputStream inputStream, String fileName, String directory) throws IOException {
        Path directoryPath = Paths.get(baseUploadDir, directory);

        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
            log.debug("Created directory: {}", directoryPath);
        }

        Path targetPath = directoryPath.resolve(fileName);
        Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);

        log.info("Stored file: {}", targetPath);
        return targetPath.toString();
    }

    @Override
    public boolean exists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    @Override
    public void delete(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            Files.delete(path);
            log.info("Deleted file: {}", filePath);
        }
    }

    @Override
    public Path getPath(String filePath) {
        return Paths.get(filePath);
    }
}