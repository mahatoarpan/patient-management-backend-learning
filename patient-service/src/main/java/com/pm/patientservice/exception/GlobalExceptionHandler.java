package com.pm.patientservice.exception;

import com.pm.patientservice.dto.ResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDTO> handleValidationException(MethodArgumentNotValidException e) {
        String message = "Validation failed";
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return new ResponseEntity<>(new ResponseDTO(message, errors), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<ResponseDTO> handleAlreadyExistsException(AlreadyExistsException e) {
        String message = "Resource already exists";
        String error = e.getMessage();
        return new ResponseEntity<>(new ResponseDTO(message, error), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseDTO> handleNotFoundException(NotFoundException e) {
        String message = "Resource does not exists";
        String error = e.getMessage();
        return new ResponseEntity<>(new ResponseDTO(message, error), HttpStatus.CONFLICT);
    }
}
