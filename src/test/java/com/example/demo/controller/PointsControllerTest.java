package com.example.demo.controller;

import com.example.demo.exception.ActionException;
import com.example.demo.model.dto.LeaderboardEntry;
import com.example.demo.model.dto.PointsRequest;
import com.example.demo.model.dto.PointsResponse;
import com.example.demo.service.PointsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsControllerTest {

    @Mock
    private PointsService pointsService;

    @InjectMocks
    private PointsController pointsController;

    private static final String USER_ID = "testUser";
    private static final Long POINTS_RECORD_ID = 1L;

    @Test
    void addPoints_ShouldReturnPointsResponse() {
        // Arrange
        PointsRequest request = new PointsRequest();
        request.setUserId(USER_ID);
        request.setAmount(100);
        request.setReason("Test reason");

        PointsResponse expectedResponse = PointsResponse.builder()
            .userId(USER_ID)
            .totalPoints(100L)
            .message("Points added successfully")
            .build();

        when(pointsService.addPoints(any(PointsRequest.class))).thenReturn(expectedResponse);

        // Act
        ResponseEntity<PointsResponse> response = pointsController.addPoints(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(pointsService).addPoints(request);
    }

    @Test
    void getTotalPoints_ShouldReturnPointsResponse() throws ActionException {
        // Arrange
        PointsResponse expectedResponse = PointsResponse.builder()
            .userId(USER_ID)
            .totalPoints(500L)
            .build();

        when(pointsService.getTotalPoints(USER_ID)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<PointsResponse> response = pointsController.getTotalPoints(USER_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(pointsService).getTotalPoints(USER_ID);
    }

    @Test
    void getLeaderboard_ShouldReturnLeaderboardEntries() {
        // Arrange
        List<LeaderboardEntry> expectedLeaderboard = Arrays.asList(
            new LeaderboardEntry("user1", 1000L),
            new LeaderboardEntry("user2", 800L)
        );

        when(pointsService.getLeaderboard()).thenReturn(expectedLeaderboard);

        // Act
        ResponseEntity<List<LeaderboardEntry>> response = pointsController.getLeaderboard();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedLeaderboard, response.getBody());
        verify(pointsService).getLeaderboard();
    }

    @Test
    void updateReason_ShouldReturnOkResponse() {
        // Arrange
        String newReason = "Updated reason";

        // Act
        ResponseEntity<Void> response = pointsController.updateReason(POINTS_RECORD_ID, newReason, USER_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pointsService).updateReason(POINTS_RECORD_ID, USER_ID, newReason);
    }

    @Test
    void deleteUserPoints_ShouldReturnOkResponse() {
        // Act
        ResponseEntity<Void> response = pointsController.deleteUserPoints(USER_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(pointsService).deleteUserPoints(USER_ID);
    }
}
