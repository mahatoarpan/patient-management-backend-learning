package com.pm.patientservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ResponseDTO {
    private int count;
    private Object value;
    private String message;
    private Object error;
    
    public ResponseDTO(int count, Object value) {
        this.count = count;
        this.value = value;
    }
    
    public ResponseDTO(String message, Object error) {
        this.message = message;
        this.error = error;
    }
}
