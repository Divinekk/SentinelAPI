package com.example.SentinelAPI.Entity;


import java.time.LocalDateTime;

public class DetectionResult {
    private long id;
    private String ruleTriggered;
    private String severity;
    private String sourceIp;
    private String targetEndpoint;
    private String eventCount;
    private String timeWindowMinutes;
    private String description;
    private LocalDateTime detectedAt;
}
