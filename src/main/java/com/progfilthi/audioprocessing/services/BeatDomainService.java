package com.progfilthi.audioprocessing.services;

import com.progfilthi.audioprocessing.dtos.BeatMetadataDto;
import com.progfilthi.audioprocessing.enums.BeatStatus;
import com.progfilthi.audioprocessing.models.Beat;
import com.progfilthi.audioprocessing.repositories.BeatUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Slf4j
public class BeatDomainService {

    private final BeatUploadRepository beatRepository;

    @Transactional
    public Beat createBeat(String title, String originalFileName, String originalPath) {
        Beat beat = new Beat();
        beat.setTitle(title != null && !title.isEmpty() ? title : extractTitle(originalFileName));
        beat.setOriginalFileName(originalFileName);
        beat.setFilePath(originalPath);
        beat.setBeatStatus(BeatStatus.PENDING);

        return beatRepository.save(beat);
    }

    @Transactional
    public void transitionToProcessing(Long beatId) {
        Beat beat = beatRepository.findById(beatId)
                .orElseThrow(() -> new IllegalArgumentException("Beat not found: " + beatId));

        validateStatusTransition(beat.getBeatStatus(), BeatStatus.PROCESSING);
        beat.setBeatStatus(BeatStatus.PROCESSING);
        beatRepository.save(beat);

        log.info("Beat {} transitioned to PROCESSING", beatId);
    }

    @Transactional
    public void completeProcessing(Long beatId, BeatMetadataDto metadata,
                                   String taggedPath, String hqMp3Path, String hqWavPath) {
        Beat beat = beatRepository.findById(beatId)
                .orElseThrow(() -> new IllegalArgumentException("Beat not found: " + beatId));

        validateStatusTransition(beat.getBeatStatus(), BeatStatus.COMPLETED);

        beat.setBeatStatus(BeatStatus.COMPLETED);
        beat.setDurationSeconds(beat.getDurationSeconds());
        beat.setBpm(metadata.bpm());
        beat.setFormat(metadata.format());
        beat.setTaggedFilePath(taggedPath);
        beat.setHqFilePath(hqMp3Path + "," + hqWavPath); // Store both paths

        beatRepository.save(beat);
        log.info("Beat {} processing completed", beatId);
    }

    @Transactional
    public void markAsFailed(Long beatId, String errorMessage) {
        Beat beat = beatRepository.findById(beatId)
                .orElseThrow(() -> new IllegalArgumentException("Beat not found: " + beatId));

        beat.setBeatStatus(BeatStatus.FAILED);
        beat.setErrorMessage(errorMessage); // Using description field for error
        beatRepository.save(beat);

        log.error("Beat {} marked as FAILED: {}", beatId, errorMessage);
    }

    private void validateStatusTransition(BeatStatus current, BeatStatus target) {
        boolean isValid = switch (current) {
            case PENDING -> target == BeatStatus.PROCESSING;
            case PROCESSING -> target == BeatStatus.COMPLETED || target == BeatStatus.FAILED;
            case COMPLETED, FAILED -> false; // Terminal states
        };

        if (!isValid) {
            throw new IllegalStateException(
                    String.format("Invalid status transition: %s -> %s", current, target)
            );
        }
    }

    private String extractTitle(String fileName) {
        if (fileName == null) return "Untitled";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(0, lastDot) : fileName;
    }
}