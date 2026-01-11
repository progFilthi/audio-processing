package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatProcessingDto;
import com.progfilthi.audioprocessing.dtos.BeatResponseDto;
import com.progfilthi.audioprocessing.dtos.BeatUploadDto;
import com.progfilthi.audioprocessing.enums.BeatStatus;
import com.progfilthi.audioprocessing.mappers.BeatMapper;
import com.progfilthi.audioprocessing.models.Beat;
import com.progfilthi.audioprocessing.repositories.BeatUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeatUploadService {

    private final BeatUploadRepository beatUploadRepository;
    private final BeatMapper beatMapper;
    private final MessagePublisher messagePublisher;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("wav", "mp3", "flac");

    public BeatResponseDto uploadBeat(BeatUploadDto dto) throws IOException {
        MultipartFile file = dto.file();

        // Validation
        validateFile(file);

        // Save file to disk
        String originalFilename = file.getOriginalFilename();
        String sanitizedFileName = sanitizeFileName(originalFilename);
        String uniqueFileName = System.currentTimeMillis() + "_" + sanitizedFileName;
        Path uploadPath = Paths.get(uploadDir, uniqueFileName);

        Files.createDirectories(uploadPath.getParent());
        Files.copy(file.getInputStream(), uploadPath, StandardCopyOption.REPLACE_EXISTING);

        // Map DTO to Entity
        Beat beat = beatMapper.toBeatUploadEntity(dto);

        // Ensure non-null title (Beat.title is NOT NULL in DB)
        String title = beat.getTitle();
        if (title == null || title.isBlank()) {
            // derive from file name before extension
            String baseName = sanitizedFileName;
            int dotIndex = baseName.lastIndexOf('.');
            if (dotIndex > 0) {
                baseName = baseName.substring(0, dotIndex);
            }
            beat.setTitle(baseName);
        }

        beat.setOriginalFileName(originalFilename);
        beat.setFilePath(uploadPath.toString());
        beat.setFileSize(file.getSize());
        beat.setBeatStatus(BeatStatus.PENDING);

        // Save to database
        Beat savedBeat = beatUploadRepository.save(beat);
        log.info("Beat uploaded successfully with ID: {}", savedBeat.getId());

        // Publish message to RabbitMQ via MessagePublisher
        publishProcessingMessage(savedBeat);

        return beatMapper.toResponseDto(savedBeat);
    }

    private void publishProcessingMessage(Beat beat) {
        BeatProcessingDto processingDto = new BeatProcessingDto(
                beat.getId(),
                beat.getFilePath(),
                beat.getOriginalFileName(),
                beat.getTitle()
        );
        messagePublisher.publishProcessingRequest(processingDto);
        log.info("Published processing message for beat ID: {}", beat.getId());
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }

        String extension = getFileExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Invalid file type. Allowed: " + String.join(", ", ALLOWED_EXTENSIONS)
            );
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null) return "unknown";
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }
    public List<BeatResponseDto> getAllBeats() {
        return beatUploadRepository.findAll() // returns List<Beat> or Iterable<Beat>
                .stream()
                .map(beatMapper::toResponseDto)
                .toList();
    }


}
