package com.example.demo.mq.consumers;

import com.example.demo.config.RocketMQConfig;
import com.example.demo.model.events.PointsDeletedEvent;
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
    consumerGroup = "${rocketmq.consumer.points-delete.group}",
    selectorType = SelectorType.TAG,
    selectorExpression = RocketMQConfig.POINTS_DELETE_TAG
)
public class PointsDeleteConsumer implements RocketMQListener<PointsDeletedEvent> {

    private final PointsRecordRepository pointsRecordRepository;
    private final UserTotalPointsRepository userTotalPointsRepository;
    private final RedisService redisService;

    @Override
    @Transactional
    public void onMessage(PointsDeletedEvent event) {
        log.info("Processing points delete event for user: {}", event.getUserId());

        // Remove from Redis leaderboard
        redisService.removeUserFromLeaderboard(event.getUserId());

        // Delete all points records
        pointsRecordRepository.deleteByUserId(event.getUserId());

        // Delete total points
        userTotalPointsRepository.deleteById(event.getUserId());

        log.info("Successfully processed points delete event for user: {}", event.getUserId());
    }
}
