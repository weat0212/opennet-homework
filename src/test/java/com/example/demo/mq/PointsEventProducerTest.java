package com.example.demo.mq;

import com.example.demo.config.RocketMQConfig;
import com.example.demo.model.events.PointsAddedEvent;
import com.example.demo.model.events.PointsDeletedEvent;
import com.example.demo.model.events.PointsReasonUpdateEvent;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointsEventProducerTest {

    @Mock
    private RocketMQTemplate rocketMQTemplate;

    @InjectMocks
    private PointsEventProducer pointsEventProducer;

    @Captor
    private ArgumentCaptor<Message<?>> messageCaptor;

    @Test
    void sendPointsAddEvent_ShouldSendMessageWithCorrectPayload() {
        // Arrange
        String userId = "testUser";
        Integer pointsChange = 100;
        String reason = "Test reason";
        String expectedDestination = RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_ADD_TAG;

        // Act
        pointsEventProducer.sendPointsAddEvent(userId, pointsChange, reason);

        // Assert
        verify(rocketMQTemplate).asyncSend(eq(expectedDestination), messageCaptor.capture(), any(SendCallback.class), eq(10000L));

        Message<?> capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.getPayload() instanceof PointsAddedEvent);
        
        PointsAddedEvent event = (PointsAddedEvent) capturedMessage.getPayload();
        assertEquals(userId, event.getUserId());
        assertEquals(pointsChange, event.getPointsChange());
        assertEquals(reason, event.getReason());
        assertEquals("POINTS_ADDED", event.getEventType());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void sendPointsDeleteEvent_ShouldSendMessageWithCorrectPayload() {
        // Arrange
        String userId = "testUser";
        String expectedDestination = RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_DELETE_TAG;

        // Act
        pointsEventProducer.sendPointsDeleteEvent(userId);

        // Assert
        verify(rocketMQTemplate).asyncSend(eq(expectedDestination), messageCaptor.capture(), any(SendCallback.class), eq(10000L));

        Message<?> capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.getPayload() instanceof PointsDeletedEvent);
        
        PointsDeletedEvent event = (PointsDeletedEvent) capturedMessage.getPayload();
        assertEquals(userId, event.getUserId());
        assertEquals("POINTS_DELETED", event.getEventType());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void sendPointsReasonUpdateEvent_ShouldSendMessageWithCorrectPayload() {
        // Arrange
        String userId = "testUser";
        Long pointsRecordId = 1L;
        String newReason = "Updated reason";
        String expectedDestination = RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_UPDATE_TAG;

        // Act
        pointsEventProducer.sendPointsReasonUpdateEvent(userId, pointsRecordId, newReason);

        // Assert
        verify(rocketMQTemplate).asyncSend(eq(expectedDestination), messageCaptor.capture(), any(SendCallback.class), eq(10000L));

        Message<?> capturedMessage = messageCaptor.getValue();
        assertTrue(capturedMessage.getPayload() instanceof PointsReasonUpdateEvent);
        
        PointsReasonUpdateEvent event = (PointsReasonUpdateEvent) capturedMessage.getPayload();
        assertEquals(userId, event.getUserId());
        assertEquals(pointsRecordId, event.getPointsRecordId());
        assertEquals(newReason, event.getNewReason());
        assertEquals("POINTS_REASON_UPDATED", event.getEventType());
        assertNotNull(event.getTimestamp());
    }

    @Test
    void sendMessage_WhenExceptionOccurs_ShouldThrowRuntimeException() {
        // Arrange
        String userId = "testUser";
        Integer pointsChange = 100;
        String reason = "Test reason";
        
        doThrow(new RuntimeException("RocketMQ error"))
            .when(rocketMQTemplate)
            .asyncSend(anyString(), any(Message.class), any(SendCallback.class), anyLong());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> 
            pointsEventProducer.sendPointsAddEvent(userId, pointsChange, reason));
    }

    @Test
    void sendMessage_ShouldUseCorrectTimeout() {
        // Arrange
        String userId = "testUser";
        Integer pointsChange = 100;
        String reason = "Test reason";
        String expectedDestination = RocketMQConfig.POINTS_TOPIC + ":" + RocketMQConfig.POINTS_ADD_TAG;

        // Act
        pointsEventProducer.sendPointsAddEvent(userId, pointsChange, reason);

        // Assert
        verify(rocketMQTemplate).asyncSend(
            eq(expectedDestination),
            any(Message.class),
            any(SendCallback.class),
            eq(10000L)  // Verify 10 second timeout
        );
    }
}
