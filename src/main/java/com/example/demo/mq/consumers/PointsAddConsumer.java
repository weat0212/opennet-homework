package com.example.demo.mq.consumers;

import com.example.demo.config.RocketMQConfig;
import com.example.demo.model.PointsRecord;
import com.example.demo.model.UserTotalPoints;
import com.example.demo.model.events.PointsAddedEvent;
import com.example.demo.repository.PointsRecordRepository;
import com.example.demo.repository.UserTotalPointsRepository;
import com.example.demo.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.SelectorType;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
    topic = RocketMQConfig.POINTS_TOPIC,
    consumerGroup = "${rocketmq.consumer.points-add.group}",
    selectorType = SelectorType.TAG,
    selectorExpression = RocketMQConfig.POINTS_ADD_TAG
)
public class PointsAddConsumer implements RocketMQListener<PointsAddedEvent> {

    private final PointsRecordRepository pointsRecordRepository;
    private final UserTotalPointsRepository userTotalPointsRepository;
    private final RedisService redisService;

    @Override
    @Transactional
    public void onMessage(PointsAddedEvent event) {
        log.info("Processing points add event for user: {}", event.getUserId());

        // Save points record
        PointsRecord record = new PointsRecord();
        record.setUserId(event.getUserId());
        record.setAmount(event.getPointsChange());
        record.setReason(event.getReason());
        pointsRecordRepository.save(record);

        // Update total points
        UserTotalPoints totalPoints = userTotalPointsRepository
            .findById(event.getUserId())
            .orElseGet(() -> {
                UserTotalPoints newPoints = new UserTotalPoints();
                newPoints.setUserId(event.getUserId());
                newPoints.setTotalPoints(0L);
                return newPoints;
            });

        totalPoints.setTotalPoints(totalPoints.getTotalPoints() + event.getPointsChange());
        userTotalPointsRepository.save(totalPoints);

        // Update Redis leaderboard
        redisService.updateLeaderboard(event.getUserId(), totalPoints.getTotalPoints());

        log.info("Successfully processed points add event for user: {}", event.getUserId());
    }
}
