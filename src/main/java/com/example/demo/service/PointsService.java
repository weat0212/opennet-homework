package com.example.demo.service;

import com.example.demo.exception.ActionException;
import com.example.demo.model.dto.LeaderboardEntry;
import com.example.demo.model.dto.PointsRequest;
import com.example.demo.model.dto.PointsResponse;

import java.util.List;

public interface PointsService {

    PointsResponse addPoints(PointsRequest request);

    PointsResponse getTotalPoints(String userId) throws ActionException;

    List<LeaderboardEntry> getLeaderboard();

    void updateReason(Long pointsRecordId, String userId, String newReason);

    void deleteUserPoints(String userId);
}