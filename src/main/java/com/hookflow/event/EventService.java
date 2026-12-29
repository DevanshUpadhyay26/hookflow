package com.hookflow.event;

import com.hookflow.exception.IdempotencyConflictException;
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
    public Event createEvent(CreateEventRequest request,
                             String idempotencyKey) {

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existingEvent = eventRepository
                    .findByIdempotencyKey(idempotencyKey);

            if (existingEvent.isPresent()) {
                Event existing = existingEvent.get();

                boolean sameRequest =
                        existing.getEventType().equals(request.getEventType())
                                && existing.getPayload().equals(request.getPayload());

                if (!sameRequest) {
                    throw new IdempotencyConflictException(
                            "Idempotency key already used with a different request"
                    );
                }

                return existing;
            }
        }

        Event event = new Event();
        event.setId(UUID.randomUUID());
        event.setEventType(request.getEventType());
        event.setPayload(request.getPayload());
        event.setStatus("PENDING");
        event.setCreatedAt(OffsetDateTime.now());
        event.setIdempotencyKey(idempotencyKey);

        Event savedEvent = eventRepository.save(event);

        log.info(
                "Event persisted: eventId={}, eventType={}",
                savedEvent.getId(),
                savedEvent.getEventType()
        );

        return savedEvent;
    }
}
