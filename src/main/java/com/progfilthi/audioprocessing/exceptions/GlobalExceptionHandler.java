package com.progfilthi.audioprocessing.exceptions;

import com.progfilthi.audioprocessing.dtos.ApiErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //400 - errors
    @ExceptionHandler(BadRequest.class)
    public ResponseEntity<ApiErrorDto> handleBadRequest(BadRequest ex,
                                                        HttpServletRequest req){
        ApiErrorDto apiError = new ApiErrorDto(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                req.getRequestURI(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    //404 - errors
    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<ApiErrorDto> handleResourceNotFound(ResourceNotFound ex,
                                                        HttpServletRequest req){
        ApiErrorDto apiError = new ApiErrorDto(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                req.getRequestURI(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }

    //409 - errors
    @ExceptionHandler(ResourceConflict.class)
    public ResponseEntity<ApiErrorDto> handleConflict(ResourceConflict ex,
                                                        HttpServletRequest req){
        ApiErrorDto apiError = new ApiErrorDto(
                ex.getMessage(),
                HttpStatus.CONFLICT.value(),
                req.getRequestURI(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }
}
