package com.example.demo.service;

import com.example.demo.model.dto.LeaderboardEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ZSetOperations<String, Object> zSetOperations;

    @InjectMocks
    private RedisService redisService;

    private static final String LEADERBOARD_KEY = "points:leaderboard";

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
    }

    @Test
    void updateLeaderboard_ShouldAddUserToLeaderboard() {
        // Arrange
        String userId = "testUser";
        Long points = 100L;

        // Act
        redisService.updateLeaderboard(userId, points);

        // Assert
        verify(zSetOperations).add(LEADERBOARD_KEY, userId, points.doubleValue());
    }

    @Test
    void getTopUsers_ShouldReturnLeaderboardEntries() {
        // Arrange
        int count = 2;
        Set<ZSetOperations.TypedTuple<Object>> mockRangeWithScores = new HashSet<>();
        
        // Create mock tuples
        ZSetOperations.TypedTuple<Object> tuple1 = createMockTuple("user1", 1000.0);
        ZSetOperations.TypedTuple<Object> tuple2 = createMockTuple("user2", 800.0);
        mockRangeWithScores.add(tuple1);
        mockRangeWithScores.add(tuple2);

        when(zSetOperations.reverseRangeWithScores(LEADERBOARD_KEY, 0, count - 1))
            .thenReturn(mockRangeWithScores);

        // Act
        List<LeaderboardEntry> result = redisService.getTopUsers(count);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(entry -> 
            entry.getUserId().equals("user1") && entry.getTotal() == 1000L));
        assertTrue(result.stream().anyMatch(entry -> 
            entry.getUserId().equals("user2") && entry.getTotal() == 800L));
    }

    @Test
    void getTopUsers_WhenNoUsers_ShouldReturnEmptyList() {
        // Arrange
        when(zSetOperations.reverseRangeWithScores(anyString(), anyLong(), anyLong()))
            .thenReturn(null);

        // Act
        List<LeaderboardEntry> result = redisService.getTopUsers(10);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void removeUserFromLeaderboard_ShouldRemoveUser() {
        // Arrange
        String userId = "testUser";

        // Act
        redisService.removeUserFromLeaderboard(userId);

        // Assert
        verify(zSetOperations).remove(LEADERBOARD_KEY, userId);
    }

    private ZSetOperations.TypedTuple<Object> createMockTuple(String value, Double score) {
        return new ZSetOperations.TypedTuple<>() {
            @Override
            public Object getValue() {
                return value;
            }

            @Override
            public Double getScore() {
                return score;
            }

            @Override
            public int compareTo(ZSetOperations.TypedTuple<Object> o) {
                return score.compareTo(o.getScore());
            }
        };
    }
}
