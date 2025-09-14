package com.example.demo.model.events;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
public abstract class BasePointsEvent {

    private String userId;

    private LocalDateTime timestamp;

    private String eventType;
}
