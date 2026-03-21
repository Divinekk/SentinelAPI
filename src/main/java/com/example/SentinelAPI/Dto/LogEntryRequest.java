package com.example.SentinelAPI.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LogEntryRequest {

    @NotBlank(message = "IP address is required")
    private String ipAddress;

    private String userId;

    @NotBlank(message = "Endpoint is required")
    private String endpoint;

    @NotBlank(message = "HTTP method is required")
    private String httpMethod;

    @NotBlank(message = "Status code is required")
    private String statusCode;

    private String requestBody;

}
