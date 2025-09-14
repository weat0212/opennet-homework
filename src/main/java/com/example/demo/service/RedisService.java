package com.example.demo.service;

import com.example.demo.model.dto.LeaderboardEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String LEADERBOARD_KEY = "points:leaderboard";

    public void updateLeaderboard(String userId, Long points) {
        redisTemplate.opsForZSet().add(LEADERBOARD_KEY, userId, points);
    }

    public List<LeaderboardEntry> getTopUsers(int count) {
        Set<ZSetOperations.TypedTuple<Object>> rangeWithScores = 
            redisTemplate.opsForZSet().reverseRangeWithScores(LEADERBOARD_KEY, 0, count - 1);

        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        if (rangeWithScores != null) {
            rangeWithScores.forEach(tuple -> {
                leaderboard.add(new LeaderboardEntry(
                    (String) tuple.getValue(),
                    tuple.getScore().longValue()
                ));
            });
        }
        return leaderboard;
    }

    public void removeUserFromLeaderboard(String userId) {
        redisTemplate.opsForZSet().remove(LEADERBOARD_KEY, userId);
    }
}
