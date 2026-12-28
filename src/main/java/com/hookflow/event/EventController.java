
package com.hookflow.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
            @Valid @RequestBody CreateEventRequest request) {

        Event event = eventService.createEvent(request);

        return Map.of(
                "id", event.getId(),
                "eventType", event.getEventType(),
                "payload", event.getPayload(),
                "status", event.getStatus(),
                "createdAt", event.getCreatedAt()
        );
    }
}
