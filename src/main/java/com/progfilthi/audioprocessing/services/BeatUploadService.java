package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatResponseDto;
import com.progfilthi.audioprocessing.dtos.BeatUploadDto;
import com.progfilthi.audioprocessing.exceptions.BadRequest;
import com.progfilthi.audioprocessing.mappers.BeatMapper;
import com.progfilthi.audioprocessing.models.Beat;
import com.progfilthi.audioprocessing.repositories.BeatUploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class BeatUploadService {

    private final BeatUploadRepository beatUploadRepository;
    private final BeatMapper beatMapper;

    @Value("${app.upload.dir}")
    private String UPLOAD_DIR;

    private static final List<String> ALLOWED_EXTENSIONS = List.of(".wav", ".mp3", ".flac");

    public BeatResponseDto uploadBeat(BeatUploadDto dto) throws IOException {
        MultipartFile file = dto.file();

        // 1. Get the validated extension (e.g., ".mp3")
        String extension = validateAndGetExtension(file);

        // 2. Extract and Sanitize only the "Base Name"
        String originalName = Objects.requireNonNull(file.getOriginalFilename());
        String baseName = originalName.substring(0, originalName.lastIndexOf("."));
        String cleanBaseName = baseName.replaceAll("[^a-zA-Z0-9]", "_");

        // 3. Construct the filename: {timestamp}_{cleanName}{extension}
        // Now 'extension' is actually used!
        String newFileName = System.currentTimeMillis() + "_" + cleanBaseName + extension;

        Path uploadPath = Path.of(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path targetPath = uploadPath.resolve(newFileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // 4. Map DTO -> Entity
        Beat beat = beatMapper.toBeatUploadEntity(dto);
        beat.setOriginalPath(targetPath.toString());
        beat.setOriginalFileName(originalName);

        // Use our cleanBaseName for the title if none provided
        if (beat.getTitle() == null || beat.getTitle().isEmpty()) {
            beat.setTitle(baseName);
        }

        Beat saved = beatUploadRepository.save(beat);
        return beatMapper.toResponseDto(saved);
    }

    private String validateAndGetExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BadRequest("File is empty");
        String name = file.getOriginalFilename();
        if (name == null || !name.contains(".")) throw new BadRequest("No extension found");

        String ext = name.substring(name.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) throw new BadRequest("Unsupported format: " + ext);

        return ext;
    }
}