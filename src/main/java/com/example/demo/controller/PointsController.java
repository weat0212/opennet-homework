package com.example.demo.controller;

import com.example.demo.exception.ActionException;
import com.example.demo.model.dto.LeaderboardEntry;
import com.example.demo.model.dto.PointsRequest;
import com.example.demo.model.dto.PointsResponse;
import com.example.demo.service.PointsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;

    @PostMapping
    public ResponseEntity<PointsResponse> addPoints(@Valid @RequestBody PointsRequest request) {
        return ResponseEntity.ok(pointsService.addPoints(request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<PointsResponse> getTotalPoints(@PathVariable String userId) throws ActionException {
        return ResponseEntity.ok(pointsService.getTotalPoints(userId));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard() {
        return ResponseEntity.ok(pointsService.getLeaderboard());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateReason(@PathVariable Long id, @RequestParam String reason, @RequestParam String userId) {
        pointsService.updateReason(id, userId, reason);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUserPoints(@PathVariable String userId) {
        pointsService.deleteUserPoints(userId);
        return ResponseEntity.ok().build();
    }
}
