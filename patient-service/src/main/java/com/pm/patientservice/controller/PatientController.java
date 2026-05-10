package com.pm.patientservice.controller;

import com.pm.patientservice.utils.requestValidators.Create;
import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.dto.ResponseDTO;
import com.pm.patientservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/patients")
@Tag(name = "Patient API", description = "API for managing patients")
public class PatientController {
    
    private final PatientService patientService;
    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }
    
    @GetMapping
    @Operation(
        summary = "Get all patients",
        description = "Retrieve a paginated list of all patients, with optional filters.",
        parameters = {
            @Parameter(name = "Authorization", in = ParameterIn.HEADER, description = "Bearer token for authentication", required = true, schema = @Schema(type = "string")),
            @Parameter(name = "skip", description = "Number of records to skip", example = "0"),
            @Parameter(name = "limit", description = "Maximum number of records to return", example = "10"),
            @Parameter(name = "filters", description = "Optional filter string", example = "john,doe")
        }, 
        responses = {
            @ApiResponse(responseCode = "200", description = "List of patients", 
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDTO.class)))
        }
    )
    public ResponseEntity<ResponseDTO> findAll(
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String filters
    ) {
        List<PatientResponseDTO> patientResponseDTOList = patientService.findAll(skip, limit, filters);
        patientResponseDTOList.forEach(patientResponseDTO -> log.info("Patient: {}", patientResponseDTO.getName()));
        return ResponseEntity.ok(new ResponseDTO(patientResponseDTOList.size(), patientResponseDTOList));
    }
    
    @GetMapping("/{patientId}")
    @Operation(
        summary = "Get patient by ID",
        description = "Retrieve a single patient by their unique identifier.",
        parameters = {
            @Parameter(name = "Authorization", in = ParameterIn.HEADER, description = "Bearer token for authentication", required = true, schema = @Schema(type = "string")),
            @Parameter(name = "patientId", description = "UUID of the patient", required = true)
        },
        responses = {
            @ApiResponse(responseCode = "200", description = "Patient found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Patient not found")
        }
    )
    public ResponseEntity<ResponseDTO> findById(@PathVariable UUID patientId) {
        PatientResponseDTO patientResponseDTO = patientService.findById(patientId);
        return ResponseEntity.ok(new ResponseDTO(1, patientResponseDTO));
    }
    
    
    @PostMapping
    @Operation(
        summary = "Create a new patient",
        description = "Add a new patient to the system. All required fields must be provided.",
        parameters = {
                @Parameter(name = "Authorization", in = ParameterIn.HEADER, description = "Bearer token for authentication", required = true, schema = @Schema(type = "string")),
        },
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Patient data", 
            required = true, 
            content = @Content(schema = @Schema(implementation = PatientRequestDTO.class))
        ),
        responses = {
            @ApiResponse(responseCode = "200", description = "Patient created",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDTO.class))), 
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    public ResponseEntity<ResponseDTO> createPatient(@Validated(Create.class) @RequestBody PatientRequestDTO patientRequestDTO) {
        PatientResponseDTO patientResponseDTO = patientService.createPatient(patientRequestDTO);
        return ResponseEntity.ok(new ResponseDTO(1, patientResponseDTO));
    }
    
    @PatchMapping("/{patientId}")
    @Operation(
            summary = "Update patient (partial)",
            description = "Update one or more fields of an existing patient. Only provided fields will be updated.",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.HEADER, description = "Bearer token for authentication", required = true, schema = @Schema(type = "string")),
                    @Parameter(name = "patientId", description = "UUID of the patient", required = true)
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Fields to update",
                    required = true,
                    content = @Content(schema = @Schema(implementation = PatientRequestDTO.class))
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Patient updated",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Patient not found")
            }
    )
    public ResponseEntity<ResponseDTO> updatePatient(@PathVariable UUID patientId, @Valid @RequestBody PatientRequestDTO patientRequestDTO) {
        PatientResponseDTO patientResponseDTO = patientService.updatePatient(patientId, patientRequestDTO);
        return ResponseEntity.ok(new ResponseDTO(1, patientResponseDTO));
    }
    
    @DeleteMapping("/{patientId}")
    @Operation(
            summary = "Delete patient",
            description = "Remove a patient from the system by their unique identifier.",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.HEADER, description = "Bearer token for authentication", required = true, schema = @Schema(type = "string")),
                    @Parameter(name = "patientId", description = "UUID of the patient", required = true)
            },
            responses = {
                    @ApiResponse(responseCode = "204", description = "Patient deleted"),
                    @ApiResponse(responseCode = "404", description = "Patient not found")
            }
    )
    public ResponseEntity<Void> deletePatient(@PathVariable UUID patientId) {
        patientService.deletePatient(patientId);
        return ResponseEntity.noContent().build();
    }
}
