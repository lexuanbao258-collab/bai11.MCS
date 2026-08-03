package com.example.pharmacyredis.service;

import com.example.pharmacyredis.dto.PharmacyAlert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PharmacyAlertSubscriber {

    private static final Logger log = LoggerFactory.getLogger(PharmacyAlertSubscriber.class);

    private final ObjectMapper objectMapper;

    public PharmacyAlertSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void handleMessage(String message) {
        try {
            PharmacyAlert alert = objectMapper.readValue(message, PharmacyAlert.class);
            log.info("SUBSCRIBER NHẬN ĐƯỢC -> type={}, message={}, createdAt={}",
                    alert.type(), alert.message(), alert.createdAt());
        } catch (JsonProcessingException exception) {
            log.error("Không đọc được message Pub/Sub: {}", message, exception);
        }
    }
}
