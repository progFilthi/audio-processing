package com.progfilthi.audioprocessing.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeatProcessingMessage implements Serializable {

    private Long beatId;
    private String filePath;
    private String originalFileName;
    private String title;
}