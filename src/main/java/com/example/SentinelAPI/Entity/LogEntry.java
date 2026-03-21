package com.example.SentinelAPI.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Entity
@Table(name = "log_entries")
@Data
public class LogEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ipAddress;
    private String userId;
    private String endpoint;
    private String httpMethod;
    private String statusCode;
    private String requestBody;
    private LocalDateTime timestamp;
}