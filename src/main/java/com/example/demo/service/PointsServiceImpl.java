package com.example.demo.service;

import com.example.demo.exception.ActionException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.model.UserTotalPoints;
import com.example.demo.model.dto.LeaderboardEntry;
import com.example.demo.model.dto.PointsRequest;
import com.example.demo.model.dto.PointsResponse;
import com.example.demo.mq.PointsEventProducer;
import com.example.demo.repository.UserTotalPointsRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final UserTotalPointsRepository userTotalPointsRepository;
    private final RedisService redisService;
    private final PointsEventProducer eventProducer;

    @Override
    @CacheEvict(value = "userPoints", key = "#request.userId")
    public PointsResponse addPoints(PointsRequest request) {
        // Send event to add points
        eventProducer.sendPointsAddEvent(
            request.getUserId(),
            request.getAmount(),
            request.getReason()
        );

        // Return current total points (eventual consistency)
        UserTotalPoints totalPoints = userTotalPointsRepository
            .findById(request.getUserId())
            .orElse(new UserTotalPoints());

        return PointsResponse.builder()
            .userId(request.getUserId())
            .totalPoints(totalPoints.getTotalPoints())
            .message("Points addition request processed")
            .build();
    }

    @Override
    @Cacheable(value = "userPoints", key = "#userId")
    public PointsResponse getTotalPoints(String userId) throws ActionException {

        UserTotalPoints totalPoints = userTotalPointsRepository
            .findById(userId)
            .orElseThrow(() -> new ActionException(ErrorCode.USER_NOT_FOUND));

        return PointsResponse.builder()
            .userId(userId)
            .totalPoints(totalPoints.getTotalPoints())
            .build();
    }

    @Override
    public List<LeaderboardEntry> getLeaderboard() {
        return redisService.getTopUsers(10);
    }

    @Override
    @CacheEvict(value = "userPoints", key = "#userId")
    public void updateReason(Long pointsRecordId, String userId, String newReason) {
        eventProducer.sendPointsReasonUpdateEvent(userId, pointsRecordId, newReason);
    }

    @Override
    @CacheEvict(value = "userPoints", key = "#userId")
    public void deleteUserPoints(String userId) {
        eventProducer.sendPointsDeleteEvent(userId);
    }
}