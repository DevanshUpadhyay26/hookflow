
package com.hookflow.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private static final Logger log =
            LoggerFactory.getLogger(EventController.class);
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createEvent(
            @Valid @RequestBody CreateEventRequest request) {

        log.info("Event accepted: eventType={}", request.getEventType());

        return Map.of(
                "message", "Event accepted",
                "eventType", request.getEventType(),
                "payload", request.getPayload()
        );
    }
}
