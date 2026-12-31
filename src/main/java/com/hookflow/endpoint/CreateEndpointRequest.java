package com.hookflow.endpoint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateEndpointRequest {


    @NotBlank(message = "URL is required")
    String url;

    @Size(max=255, message = "Description must not exceed 255 characters")
    String description;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

