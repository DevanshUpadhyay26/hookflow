package com.hookflow.endpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class WebhookEndpointService {
    private static final Logger log =
            LoggerFactory.getLogger(WebhookEndpointService.class);
    private final WebhookEndpointRepository endpointRepository;

    public WebhookEndpointService(
            WebhookEndpointRepository endpointRepository) {
        this.endpointRepository = endpointRepository;
    }

    public WebhookEndpoint registerEndpoint(
            CreateEndpointRequest request) {

        WebhookEndpoint endpoint = new WebhookEndpoint();

        endpoint.setId(UUID.randomUUID());
        endpoint.setUrl(request.getUrl());
        endpoint.setDescription(request.getDescription());
        endpoint.setActive(true);
        endpoint.setCreatedAt(OffsetDateTime.now());
    log.info("Webhook endpoint registered with " +
            "id = {} ," +
            "URL = {}" +
            "Description = {}",
            endpoint.getId(), endpoint.getUrl(), endpoint.getDescription());
        return endpointRepository.save(endpoint);
    }
}
