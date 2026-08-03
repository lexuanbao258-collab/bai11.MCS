package com.example.pharmacyredis.service;

import com.example.pharmacyredis.config.RedisPubSubConfig;
import com.example.pharmacyredis.dto.PharmacyAlert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PharmacyAlertPublisher {

    private static final Logger log = LoggerFactory.getLogger(PharmacyAlertPublisher.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public PharmacyAlertPublisher(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(PharmacyAlert alert) {
        try {
            String json = objectMapper.writeValueAsString(alert);
            redisTemplate.convertAndSend(RedisPubSubConfig.PHARMACY_ALERTS_CHANNEL, json);
            log.info("PUBLISH [{}] {}", RedisPubSubConfig.PHARMACY_ALERTS_CHANNEL, json);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Không thể chuyển thông báo sang JSON", exception);
        }
    }
}
