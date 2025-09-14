package com.example.demo.model.dto;

import lombok.Data;
import lombok.Builder;
import java.io.Serializable;

@Data
@Builder
public class PointsResponse implements Serializable {

    private String userId;

    private Long totalPoints;

    private String message;
}
