package com.progfilthi.audioprocessing.mappers;

import com.progfilthi.audioprocessing.dtos.BeatResponseDto;
import com.progfilthi.audioprocessing.dtos.BeatUploadDto;
import com.progfilthi.audioprocessing.models.Beat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BeatMapper {

    @Mapping(target = "originalFileName", source = "file.originalFilename")
    @Mapping(target = "beatStatus", constant = "PENDING")
    @Mapping(target = "originalPath", ignore = true)
    Beat toBeatUploadEntity(BeatUploadDto dto);

    // Add this for the response
    BeatResponseDto toResponseDto(Beat beat);
}