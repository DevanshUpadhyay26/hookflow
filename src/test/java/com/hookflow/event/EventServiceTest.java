package com.hookflow.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hookflow.exception.IdempotencyConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createEvent_shouldSaveEventWithPendingStatus() throws Exception {
        // Arrange
        CreateEventRequest request = new CreateEventRequest();
        request.setEventType("order.created");

        JsonNode payload = objectMapper.readTree(
                """
                {
                    "orderId": 123,
                    "amount": 499
                }
                """
        );
        request.setPayload(payload);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Event result = eventService.createEvent(request, null);

        // Assert
        assertNotNull(result.getId());
        assertEquals("order.created", result.getEventType());
        assertEquals(payload, result.getPayload());
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getCreatedAt());

        verify(eventRepository, times(1)).save(any(Event.class));
    }

    @Test
    void createEvent_shouldReturnExistingEventForSameKeyAndPayload()
            throws Exception {

        // Arrange
        CreateEventRequest request = new CreateEventRequest();
        request.setEventType("order.created");
        request.setPayload(objectMapper.readTree(
                """
                {
                    "orderId": 123,
                    "amount": 499
                }
                """
        ));

        Event existingEvent = new Event();
        existingEvent.setId(UUID.randomUUID());
        existingEvent.setEventType("order.created");
        existingEvent.setPayload(request.getPayload());
        existingEvent.setStatus("PENDING");
        existingEvent.setCreatedAt(OffsetDateTime.now());
        existingEvent.setIdempotencyKey("order-123");

        when(eventRepository.findByIdempotencyKey("order-123"))
                .thenReturn(Optional.of(existingEvent));

        // Act
        Event result = eventService.createEvent(request, "order-123");

        // Assert
        assertEquals(existingEvent.getId(), result.getId());

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void createEvent_shouldThrowConflictForSameKeyAndDifferentPayload()
            throws Exception {

        // Arrange
        CreateEventRequest request = new CreateEventRequest();
        request.setEventType("order.created");
        request.setPayload(objectMapper.readTree(
                """
                {
                    "orderId": 123,
                    "amount": 48
                }
                """
        ));

        Event existingEvent = new Event();
        existingEvent.setId(UUID.randomUUID());
        existingEvent.setEventType("order.created");
        existingEvent.setPayload(objectMapper.readTree(
                """
                {
                    "orderId": 123,
                    "amount": 499
                }
                """
        ));
        existingEvent.setStatus("PENDING");
        existingEvent.setCreatedAt(OffsetDateTime.now());
        existingEvent.setIdempotencyKey("order-123");

        when(eventRepository.findByIdempotencyKey("order-123"))
                .thenReturn(Optional.of(existingEvent));

        // Act and Assert
        assertThrows(
                IdempotencyConflictException.class,
                () -> eventService.createEvent(request, "order-123")
        );

        verify(eventRepository, never()).save(any(Event.class));
    }
}