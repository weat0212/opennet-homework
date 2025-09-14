package com.example.demo.mq.consumers;

import com.example.demo.model.PointsRecord;
import com.example.demo.model.UserTotalPoints;
import com.example.demo.model.events.PointsAddedEvent;
import com.example.demo.repository.PointsRecordRepository;
import com.example.demo.repository.UserTotalPointsRepository;
import com.example.demo.service.RedisService;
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
class PointsAddConsumerTest {

    @Mock
    private PointsRecordRepository pointsRecordRepository;

    @Mock
    private UserTotalPointsRepository userTotalPointsRepository;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private PointsAddConsumer pointsAddConsumer;

    @Captor
    private ArgumentCaptor<PointsRecord> pointsRecordCaptor;

    @Captor
    private ArgumentCaptor<UserTotalPoints> userTotalPointsCaptor;

    @Test
    void onMessage_WhenUserExists_ShouldUpdatePointsAndLeaderboard() {
        // Arrange
        String userId = "testUser";
        Long pointsChange = 100L;
        String reason = "Test reason";
        Long existingPoints = 500L;

        PointsAddedEvent event = PointsAddedEvent.builder()
            .userId(userId)
            .pointsChange(pointsChange.intValue())
            .reason(reason)
            .build();

        UserTotalPoints existingTotalPoints = new UserTotalPoints();
        existingTotalPoints.setUserId(userId);
        existingTotalPoints.setTotalPoints(existingPoints);

        when(userTotalPointsRepository.findById(userId)).thenReturn(Optional.of(existingTotalPoints));
        when(pointsRecordRepository.save(any(PointsRecord.class))).thenAnswer(i -> i.getArguments()[0]);
        when(userTotalPointsRepository.save(any(UserTotalPoints.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        pointsAddConsumer.onMessage(event);

        // Assert
        verify(pointsRecordRepository).save(pointsRecordCaptor.capture());
        PointsRecord savedRecord = pointsRecordCaptor.getValue();
        assertEquals(userId, savedRecord.getUserId());
        assertTrue(pointsChange.intValue() == savedRecord.getAmount());
        assertEquals(reason, savedRecord.getReason());

        verify(userTotalPointsRepository).save(userTotalPointsCaptor.capture());
        UserTotalPoints savedTotalPoints = userTotalPointsCaptor.getValue();
        assertEquals(userId, savedTotalPoints.getUserId());
        assertEquals(existingPoints + pointsChange, savedTotalPoints.getTotalPoints());

        verify(redisService).updateLeaderboard(userId, existingPoints + pointsChange);
    }

    @Test
    void onMessage_WhenUserDoesNotExist_ShouldCreateNewUserAndUpdatePoints() {
        // Arrange
        String userId = "newUser";
        Long pointsChange = 100L;
        String reason = "Test reason";

        PointsAddedEvent event = PointsAddedEvent.builder()
            .userId(userId)
            .pointsChange(pointsChange.intValue())
            .reason(reason)
            .build();

        when(userTotalPointsRepository.findById(userId)).thenReturn(Optional.empty());
        when(pointsRecordRepository.save(any(PointsRecord.class))).thenAnswer(i -> i.getArguments()[0]);
        when(userTotalPointsRepository.save(any(UserTotalPoints.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        pointsAddConsumer.onMessage(event);

        // Assert
        verify(pointsRecordRepository).save(pointsRecordCaptor.capture());
        PointsRecord savedRecord = pointsRecordCaptor.getValue();
        assertEquals(userId, savedRecord.getUserId());
        assertTrue(pointsChange.intValue() == savedRecord.getAmount());
        assertEquals(reason, savedRecord.getReason());

        verify(userTotalPointsRepository).save(userTotalPointsCaptor.capture());
        UserTotalPoints savedTotalPoints = userTotalPointsCaptor.getValue();
        assertEquals(userId, savedTotalPoints.getUserId());
        assertEquals(pointsChange, savedTotalPoints.getTotalPoints());

        verify(redisService).updateLeaderboard(userId, pointsChange);
    }
}
