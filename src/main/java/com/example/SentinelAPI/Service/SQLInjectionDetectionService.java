package com.example.SentinelAPI.Service;

import com.example.SentinelAPI.Entity.DetectionResult;
import com.example.SentinelAPI.Entity.LogEntry;
import com.example.SentinelAPI.Repository.DetectionResultRepo;
import com.example.SentinelAPI.Repository.LogEntryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SQLInjectionDetectionService {

    private final LogEntryRepo logEntryRepo;
    private final DetectionResultRepo detectionResultRepo;

    public List<DetectionResult> detect() {

        // Get all logs
        List<LogEntry> allLogs = logEntryRepo.findAll();

        // Define dangerous patterns
        List<String> dangerousPatterns = new ArrayList<>();
        dangerousPatterns.add("'");
        dangerousPatterns.add("OR 1=1");
        dangerousPatterns.add("UNION");
        dangerousPatterns.add("SELECT");
        dangerousPatterns.add("DROP");
        dangerousPatterns.add("--");
        dangerousPatterns.add("INSERT");
        dangerousPatterns.add("DELETE");

        List<DetectionResult> results = new ArrayList<>();

        // Check each log
        for (LogEntry log : allLogs) {

            boolean isSuspicious = false;
            String matchedPattern = "";

            // Check requestBody
            if (log.getRequestBody() != null) {
                for (String pattern : dangerousPatterns) {
                    if (log.getRequestBody().toUpperCase().contains(pattern.toUpperCase())) {
                        isSuspicious = true;
                        matchedPattern = pattern;
                        break;
                    }
                }
            }

            // Check endpoint URL
            if (!isSuspicious && log.getEndpoint() != null) {
                for (String pattern : dangerousPatterns) {
                    if (log.getEndpoint().toUpperCase().contains(pattern.toUpperCase())) {
                        isSuspicious = true;
                        matchedPattern = pattern;
                        break;
                    }
                }
            }

            // If suspicious save a detection
            if (isSuspicious) {
                DetectionResult result = new DetectionResult();
                result.setRuleTriggered("SQL_INJECTION");
                result.setSeverity("HIGH");
                result.setSourceIp(log.getIpAddress());
                result.setEventCount(1);
                result.setTimeWindowMinutes(0);
                result.setDescription("SQLi pattern detected: " + matchedPattern + " in request from IP " + log.getIpAddress());
                result.setDetectedAt(LocalDateTime.now());
                detectionResultRepo.save(result);
                results.add(result);
            }
        }

        return results;
    }
}