package com.example.demo.repository;

import com.example.demo.model.UserTotalPoints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface UserTotalPointsRepository extends JpaRepository<UserTotalPoints, String> {
    @Query("SELECT u FROM UserTotalPoints u ORDER BY u.totalPoints DESC LIMIT 10")
    List<UserTotalPoints> findTop10ByOrderByTotalPointsDesc();
}
