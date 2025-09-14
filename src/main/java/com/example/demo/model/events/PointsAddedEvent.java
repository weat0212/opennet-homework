package com.example.demo.model.events;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PointsAddedEvent extends BasePointsEvent {
    private Integer pointsChange;
    private String reason;
}
