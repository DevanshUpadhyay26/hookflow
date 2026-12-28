package com.hookflow.event;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateEventRequest {

    @NotBlank(message = "Event type is required")
    private String eventType;

    @NotNull(message = "Payload is required")
    private JsonNode payload;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public JsonNode getPayload() {
        return payload;
    }

    public void setPayload(@NotBlank JsonNode payload) {
        this.payload = payload;
    }
}
