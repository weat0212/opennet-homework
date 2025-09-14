package com.example.demo.mq.consumers;

import com.example.demo.model.PointsRecord;
import com.example.demo.model.events.PointsReasonUpdateEvent;
import com.example.demo.repository.PointsRecordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsReasonUpdateConsumerTest {

    @Mock
    private PointsRecordRepository pointsRecordRepository;

    @InjectMocks
    private PointsReasonUpdateConsumer pointsReasonUpdateConsumer;

    @Captor
    private ArgumentCaptor<PointsRecord> pointsRecordCaptor;

    @Test
    void onMessage_WhenRecordExists_ShouldUpdateReason() {
        // Arrange
        Long recordId = 1L;
        String userId = "testUser";
        String newReason = "Updated reason";
        
        PointsRecord existingRecord = new PointsRecord();
        existingRecord.setId(recordId);
        existingRecord.setUserId(userId);
        existingRecord.setReason("Original reason");
        existingRecord.setAmount(100);

        PointsReasonUpdateEvent event = PointsReasonUpdateEvent.builder()
            .pointsRecordId(recordId)
            .userId(userId)
            .newReason(newReason)
            .build();

        when(pointsRecordRepository.findById(recordId)).thenReturn(Optional.of(existingRecord));
        when(pointsRecordRepository.save(any(PointsRecord.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        pointsReasonUpdateConsumer.onMessage(event);

        // Assert
        verify(pointsRecordRepository).save(pointsRecordCaptor.capture());
        PointsRecord savedRecord = pointsRecordCaptor.getValue();
        assertEquals(recordId, savedRecord.getId());
        assertEquals(newReason, savedRecord.getReason());
        assertNotNull(savedRecord.getUpdatedAt());
    }

    @Test
    void onMessage_WhenRecordNotFound_ShouldThrowException() {
        // Arrange
        Long recordId = 1L;
        String userId = "testUser";
        String newReason = "Updated reason";

        PointsReasonUpdateEvent event = PointsReasonUpdateEvent.builder()
            .pointsRecordId(recordId)
            .userId(userId)
            .newReason(newReason)
            .build();

        when(pointsRecordRepository.findById(recordId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> pointsReasonUpdateConsumer.onMessage(event));
        verify(pointsRecordRepository, never()).save(any());
    }
}
