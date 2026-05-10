package com.pm.patientservice.kafka;

import com.google.protobuf.util.JsonFormat;
import com.google.protobuf.Timestamp;
import com.pm.patientservice.model.Patient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

import java.time.Instant;
import java.util.Arrays;

@Slf4j
@Service
public class KafkaProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    
    public KafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void sendEvent(Patient  patient) {
        
        
        
        try {
            String jsonEvent = JsonFormat.printer().print(buildPayload(patient));
            kafkaTemplate.send("patient", jsonEvent)
                    .whenComplete((result, ex) -> {;
                        if (ex != null) {
                            log.error("Failed to send PATIENT_CREATED event: {}", ex.getMessage());
                            log.error(Arrays.toString(ex.getStackTrace()));
                        } else {
                            log.info("Successfully sent PATIENT_CREATED event to topic 'patient' at offset {}", result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Error sending PATIENT_CREATED event: {}", e.getMessage());
            log.error(Arrays.toString(e.getStackTrace()));
        }
    }
    
    private PatientEvent buildPayload(Patient patient) {
        Instant now = Instant.now();
        Timestamp timestamp = Timestamp.newBuilder()
                .setSeconds(now.getEpochSecond())
                .setNanos(now.getNano())
                .build();
        return PatientEvent.newBuilder()
                .setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_CREATED")
                .setTimestamp(timestamp)
                .build();
    }
    
}
