package com.example.demo.mq;

import com.example.demo.config.RocketMQConfig;
import com.example.demo.model.events.PointsAddedEvent;
import com.example.demo.model.events.PointsDeletedEvent;
import com.example.demo.model.events.PointsReasonUpdateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PointsEventProducer {

    private final RocketMQTemplate rocketMQTemplate;

    public void sendPointsAddEvent(String userId, Integer pointsChange, String reason) {
        PointsAddedEvent event = PointsAddedEvent.builder()
            .userId(userId)
            .pointsChange(pointsChange)
            .reason(reason)
            .timestamp(LocalDateTime.now())
            .eventType("POINTS_ADDED")
            .build();

        Message<PointsAddedEvent> message = MessageBuilder.withPayload(event).build();
        sendMessageAsync(RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_ADD_TAG, message);
    }

    public void sendPointsDeleteEvent(String userId) {
        PointsDeletedEvent event = PointsDeletedEvent.builder()
            .userId(userId)
            .timestamp(LocalDateTime.now())
            .eventType("POINTS_DELETED")
            .build();

        Message<PointsDeletedEvent> message = MessageBuilder.withPayload(event).build();
        sendMessageAsync(RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_DELETE_TAG, message);
    }

    public void sendPointsReasonUpdateEvent(String userId, Long pointsRecordId, String newReason) {
        PointsReasonUpdateEvent event = PointsReasonUpdateEvent.builder()
            .userId(userId)
            .pointsRecordId(pointsRecordId)
            .newReason(newReason)
            .timestamp(LocalDateTime.now())
            .eventType("POINTS_REASON_UPDATED")
            .build();

        Message<PointsReasonUpdateEvent> message = MessageBuilder.withPayload(event).build();
        sendMessageAsync(RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_UPDATE_TAG, message);
    }

    private void sendMessageAsync(String destination, Message<?> message) {
        try {
            log.debug("Attempting to send message to {}, content: {}", destination, message.getPayload());

            rocketMQTemplate.asyncSend(destination, message, new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    log.info("Message sent successfully to {}, msgId: {}, queueId: {}, brokerName: {}",
                        destination,
                        sendResult.getMsgId(),
                        sendResult.getMessageQueue().getQueueId(),
                        sendResult.getMessageQueue().getBrokerName());
                }

                @Override
                public void onException(Throwable throwable) {
                    log.error("Failed to send message to {}, destination: {}, error: {}",
                        destination,
                        message.getPayload(),
                        throwable.getMessage(),
                        throwable);

                    if (throwable instanceof MQClientException) {
                        MQClientException mqException = (MQClientException) throwable;
                        log.error("RocketMQ error code: {}, error message: {}",
                            mqException.getResponseCode(),
                            mqException.getErrorMessage());
                    }
                }
            }, 10000L);  // Explicit timeout of 10 seconds
        } catch (Exception e) {
            log.error("Critical error while sending message to {}, error: {}",
                destination, e.getMessage(), e);
            throw new RuntimeException("Failed to send message to RocketMQ", e);
        }
    }
}