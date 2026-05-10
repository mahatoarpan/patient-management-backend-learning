package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exception.AlreadyExistsException;
import com.pm.patientservice.exception.NotFoundException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class PatientService {
    
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;
    
    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }
    
    public List<PatientResponseDTO> findAll(int skip, int limit, String filters) {
        int page = skip / limit;
        Pageable pageable = PageRequest.of(skip, limit);
        
        // TODO: Add filtration logic
        Page<Patient> patients = patientRepository.findAll(pageable);
        return patients.stream()    
                .map(PatientMapper::toDTO).toList();
    };
    
    public PatientResponseDTO findById(UUID id) {
        Optional<Patient> patientOptional = patientRepository.findById(id);
        if (patientOptional.isEmpty()) {
            throw new NotFoundException("Patient not found");
        }
        return PatientMapper.toDTO(patientOptional.get());
    }
    
    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new AlreadyExistsException("Patient with this email already exists");
        }
        Patient newPatient = PatientMapper.toModel(patientRequestDTO);
        Patient createdPatient = patientRepository.save(newPatient);
        
        billingServiceGrpcClient.createBillingAccount(
                createdPatient.getId().toString(),
                createdPatient.getName(),
                createdPatient.getEmail()
        );
        
        kafkaProducer.sendEvent(createdPatient);
        
        return PatientMapper.toDTO(createdPatient);
    }
    
    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Patient not found with ID: " + id));
        if (patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(), id)) {
            throw new AlreadyExistsException("Email already registered to another patient");
        }
        BeanUtils.copyProperties(patientRequestDTO, patient, getNullPropertyNames(patientRequestDTO));
        patientRepository.save(patient);
        return PatientMapper.toDTO(patient);
    }
    
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
    
    private String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        
        return Arrays.stream(pds)               
                .map(java.beans.PropertyDescriptor::getName)
                .filter(name -> src.getPropertyValue(name) == null)
                .toArray(String[]::new);
    }
    
    
    
}
