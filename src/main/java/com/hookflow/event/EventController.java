
package com.hookflow.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createEvent(
            @Valid @RequestBody CreateEventRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false)
            String idempotencyKey
    ) {

        Event event = eventService.createEvent(request, idempotencyKey);

        return Map.of(
                "id", event.getId(),
                "eventType", event.getEventType(),
                "payload", event.getPayload(),
                "status", event.getStatus(),
                "createdAt", event.getCreatedAt()
        );
    }
}
