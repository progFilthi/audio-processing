package com.progfilthi.audioprocessing.repositories;

import com.progfilthi.audioprocessing.models.Beat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeatUploadRepository extends JpaRepository<Beat, Long> {
}
