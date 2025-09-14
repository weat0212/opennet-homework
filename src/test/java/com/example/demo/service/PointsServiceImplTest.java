package com.example.demo.service;

import com.example.demo.exception.ActionException;
import com.example.demo.model.UserTotalPoints;
import com.example.demo.model.dto.LeaderboardEntry;
import com.example.demo.model.dto.PointsRequest;
import com.example.demo.model.dto.PointsResponse;
import com.example.demo.mq.PointsEventProducer;
import com.example.demo.repository.UserTotalPointsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsServiceImplTest {

    @Mock
    private UserTotalPointsRepository userTotalPointsRepository;

    @Mock
    private RedisService redisService;

    @Mock
    private PointsEventProducer eventProducer;

    @InjectMocks
    private PointsServiceImpl pointsService;

    private static final String USER_ID = "testUser";
    private static final Long POINTS_RECORD_ID = 1L;

    @Test
    void addPoints_ShouldSendEventAndReturnCurrentPoints() {
        // Arrange
        PointsRequest request = new PointsRequest();
        request.setUserId(USER_ID);
        request.setAmount(100);
        request.setReason("Test reason");

        UserTotalPoints totalPoints = new UserTotalPoints();
        totalPoints.setUserId(USER_ID);
        totalPoints.setTotalPoints(500L);

        when(userTotalPointsRepository.findById(USER_ID)).thenReturn(Optional.of(totalPoints));

        // Act
        PointsResponse response = pointsService.addPoints(request);

        // Assert
        verify(eventProducer).sendPointsAddEvent(USER_ID, 100, "Test reason");
        assertEquals(USER_ID, response.getUserId());
        assertEquals(500, response.getTotalPoints());
        assertEquals("Points addition request processed", response.getMessage());
    }

    @Test
    void addPoints_WhenUserNotFound_ShouldCreateNewUserTotalPoints() {
        // Arrange
        PointsRequest request = new PointsRequest();
        request.setUserId(USER_ID);
        request.setAmount(100);
        request.setReason("Test reason");

        when(userTotalPointsRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // Act
        PointsResponse response = pointsService.addPoints(request);

        // Assert
        verify(eventProducer).sendPointsAddEvent(USER_ID, 100, "Test reason");
        assertEquals(USER_ID, response.getUserId());
        assertEquals(0, response.getTotalPoints());
        assertEquals("Points addition request processed", response.getMessage());
    }

    @Test
    void getTotalPoints_ShouldReturnUserPoints() throws ActionException {
        // Arrange
        UserTotalPoints totalPoints = new UserTotalPoints();
        totalPoints.setUserId(USER_ID);
        totalPoints.setTotalPoints(500L);

        when(userTotalPointsRepository.findById(USER_ID)).thenReturn(Optional.of(totalPoints));

        // Act
        PointsResponse response = pointsService.getTotalPoints(USER_ID);

        // Assert
        assertEquals(USER_ID, response.getUserId());
        assertEquals(500, response.getTotalPoints());
    }

    @Test
    void getTotalPoints_WhenUserNotFound_ShouldThrowException() {
        // Arrange
        when(userTotalPointsRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ActionException.class, () -> pointsService.getTotalPoints(USER_ID));
    }

    @Test
    void getLeaderboard_ShouldReturnTopUsers() {
        // Arrange
        List<LeaderboardEntry> expectedLeaderboard = Arrays.asList(
            new LeaderboardEntry("user1", 1000L),
            new LeaderboardEntry("user2", 800L)
        );
        when(redisService.getTopUsers(10)).thenReturn(expectedLeaderboard);

        // Act
        List<LeaderboardEntry> actualLeaderboard = pointsService.getLeaderboard();

        // Assert
        assertEquals(expectedLeaderboard, actualLeaderboard);
        verify(redisService).getTopUsers(10);
    }

    @Test
    void updateReason_ShouldSendUpdateEvent() {
        // Arrange
        String newReason = "Updated reason";

        // Act
        pointsService.updateReason(POINTS_RECORD_ID, USER_ID, newReason);

        // Assert
        verify(eventProducer).sendPointsReasonUpdateEvent(USER_ID, POINTS_RECORD_ID, newReason);
    }

    @Test
    void deleteUserPoints_ShouldSendDeleteEvent() {
        // Act
        pointsService.deleteUserPoints(USER_ID);

        // Assert
        verify(eventProducer).sendPointsDeleteEvent(USER_ID);
    }
}
