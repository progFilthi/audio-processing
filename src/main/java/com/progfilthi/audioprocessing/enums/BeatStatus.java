package com.progfilthi.audioprocessing.enums;

public enum BeatStatus {
    PENDING,      // Just uploaded, waiting in queue
    PROCESSING,   // Currently being processed by FFmpeg
    COMPLETED,    // Successfully processed
    FAILED        // Processing failed
}