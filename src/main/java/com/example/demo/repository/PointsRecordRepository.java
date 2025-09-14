package com.example.demo.repository;

import com.example.demo.model.PointsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {
    List<PointsRecord> findByUserId(String userId);

    @Query("SELECT SUM(p.amount) FROM PointsRecord p WHERE p.userId = :userId")
    Long calculateTotalPointsByUserId(@Param("userId") String userId);

    void deleteByUserId(String userId);
}
