package com.hookflow.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EventService {
    private static final Logger log =
            LoggerFactory.getLogger(EventService.class);
    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Event createEvent(CreateEventRequest request) {
        Event event = new Event();
        event.setId(UUID.randomUUID());
        event.setEventType(request.getEventType());
        event.setPayload(request.getPayload());
        event.setStatus("PENDING");
        event.setCreatedAt(OffsetDateTime.now());

        Event savedEvent = eventRepository.save(event);

        log.info(
                "Event persisted: eventId={}, eventType={}",
                savedEvent.getId(),
                savedEvent.getEventType()
        );

        return savedEvent;
    }
}
