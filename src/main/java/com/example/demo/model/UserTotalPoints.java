package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_total_points")
public class UserTotalPoints {
    @Id
    @Column(name = "user_id")
    private String userId;

    @Column(name = "total_points", nullable = false)
    private Long totalPoints = 0L;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
