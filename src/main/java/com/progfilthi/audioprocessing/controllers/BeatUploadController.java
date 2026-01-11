package com.progfilthi.audioprocessing.controllers;

import com.progfilthi.audioprocessing.dtos.BeatResponseDto;
import com.progfilthi.audioprocessing.dtos.BeatUploadDto;
import com.progfilthi.audioprocessing.services.BeatUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/beats")
@RequiredArgsConstructor
public class BeatUploadController {

    private final BeatUploadService beatUploadService;

    //upload beats -> 200 success

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BeatResponseDto> uploadBeat(@ModelAttribute BeatUploadDto dto) throws IOException {
        BeatResponseDto uploadedBeat = beatUploadService.uploadBeat(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(uploadedBeat);
    }

    @GetMapping
    public ResponseEntity<List<BeatResponseDto>> getAllBeats() {
        List<BeatResponseDto> beats = beatUploadService.getAllBeats();
        return ResponseEntity.ok(beats); // 200 OK with JSON array
    };


}
