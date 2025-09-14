package com.example.demo.mq.consumers;

import java.time.LocalDateTime;

import com.example.demo.config.RocketMQConfig;
import com.example.demo.model.PointsRecord;
import com.example.demo.model.events.PointsReasonUpdateEvent;
import com.example.demo.repository.PointsRecordRepository;
import jakarta.persistence.EntityNotFoundException;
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
    consumerGroup = "${rocketmq.consumer.points-update.group}",
    selectorType = SelectorType.TAG,
    selectorExpression = RocketMQConfig.POINTS_UPDATE_TAG
)
public class PointsReasonUpdateConsumer implements RocketMQListener<PointsReasonUpdateEvent> {

    private final PointsRecordRepository pointsRecordRepository;

    @Override
    @Transactional
    public void onMessage(PointsReasonUpdateEvent event) {
        log.info("Processing points reason update event for record: {}", event.getPointsRecordId());

        PointsRecord pointsRecord = pointsRecordRepository
            .findById(event.getPointsRecordId())
            .orElseThrow(() -> new EntityNotFoundException("Points record not found"));

        pointsRecord.setReason(event.getNewReason());
        pointsRecord.setUpdatedAt(LocalDateTime.now());
        pointsRecordRepository.save(pointsRecord);

        log.info("Successfully processed points reason update event for record: {}", event.getPointsRecordId());
    }
}
