package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;

@Configuration
public class RocketMQConfig {

    public static final String POINTS_TOPIC = "user-points-topic";
    public static final String POINTS_ADD_TAG = "points-add";
    public static final String POINTS_DELETE_TAG = "points-delete";
    public static final String POINTS_UPDATE_TAG = "points-update";

    @Bean
    public MappingJackson2MessageConverter messageConverter() {
        return new MappingJackson2MessageConverter();
    }
}