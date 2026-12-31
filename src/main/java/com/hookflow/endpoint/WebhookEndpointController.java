package com.hookflow.endpoint;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/endpoints")
public class WebhookEndpointController {

    private final WebhookEndpointService endpointService;

    public WebhookEndpointController(
            WebhookEndpointService endpointService) {
        this.endpointService = endpointService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registerEndpoint(
            @Valid @RequestBody CreateEndpointRequest request) {

        WebhookEndpoint endpoint =
                endpointService.registerEndpoint(request);

        return Map.of(
                "id", endpoint.getId(),
                "url", endpoint.getUrl(),
                "description", endpoint.getDescription() == null
                        ? "" : endpoint.getDescription(),
                "active", endpoint.isActive(),
                "createdAt", endpoint.getCreatedAt()
        );
    }
}