package com.example.SentinelAPI.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "detection_results")
@Data
public class DetectionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ruleTriggered;
    private String severity;
    private String sourceIp;
    private String targetEndpoint;
    private int eventCount;
    private int timeWindowMinutes;
    private String description;
    private LocalDateTime detectedAt;
}