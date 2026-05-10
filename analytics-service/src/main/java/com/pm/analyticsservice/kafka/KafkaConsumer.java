package com.pm.analyticsservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.util.JsonFormat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

import java.time.Instant;

@Slf4j
@Service
public class KafkaConsumer {
    
    @KafkaListener(topics = "patient", groupId = "analytics-service")
    public void consumeEvent(String event) {
        try {
            PatientEvent.Builder builder = PatientEvent.newBuilder();
            JsonFormat.parser().merge(event, builder);
            PatientEvent patientEvent = builder.build();
            Instant timestamp = Instant.ofEpochSecond(
                    patientEvent.getTimestamp().getSeconds(), 
                    patientEvent.getTimestamp().getNanos()
            );
            log.info("Received patient event: [patientId: {}, patientName: {}, patientEmail: {}, eventType: {}, timestamp: {}]", 
                    patientEvent.getPatientId(), patientEvent.getName(), patientEvent.getEmail(), patientEvent.getEventType(), timestamp);
        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing event {}", e.getMessage());
        }
    }
}
