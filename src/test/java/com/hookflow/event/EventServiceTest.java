
package com.hookflow.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
        // Arrange: prepare the incoming request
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

        // Simulate the repository saving and returning the event
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: execute the real service method
        Event result = eventService.createEvent(request);

        // Assert: verify the returned event
        assertNotNull(result.getId());
        assertEquals("order.created", result.getEventType());
        assertEquals(payload, result.getPayload());
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getCreatedAt());

        // Verify that the repository was called exactly once
        verify(eventRepository, times(1)).save(any(Event.class));
    }
}
