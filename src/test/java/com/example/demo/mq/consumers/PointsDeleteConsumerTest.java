package com.example.demo.mq.consumers;

import com.example.demo.model.events.PointsDeletedEvent;
import com.example.demo.repository.PointsRecordRepository;
import com.example.demo.repository.UserTotalPointsRepository;
import com.example.demo.service.RedisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PointsDeleteConsumerTest {

    @Mock
    private PointsRecordRepository pointsRecordRepository;

    @Mock
    private UserTotalPointsRepository userTotalPointsRepository;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private PointsDeleteConsumer pointsDeleteConsumer;

    @Test
    void onMessage_ShouldDeleteAllUserPointsData() {
        // Arrange
        String userId = "testUser";
        PointsDeletedEvent event = PointsDeletedEvent.builder()
            .userId(userId)
            .build();

        // Act
        pointsDeleteConsumer.onMessage(event);

        // Assert
        verify(redisService).removeUserFromLeaderboard(userId);
        verify(pointsRecordRepository).deleteByUserId(userId);
        verify(userTotalPointsRepository).deleteById(userId);
    }
}
