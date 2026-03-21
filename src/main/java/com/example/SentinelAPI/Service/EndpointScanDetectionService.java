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
public class EndpointScanDetectionService {

    private final LogEntryRepo logEntryRepo;
    private final DetectionResultRepo detectionResultRepo;

    public List<DetectionResult> detect() {

        // Step 1: Get logs from last 3 minutes
        LocalDateTime threeMinutesAgo = LocalDateTime.now().minusMinutes(3);
        List<LogEntry> recentLogs = logEntryRepo.findByTimestampAfter(threeMinutesAgo);

        // Step 2: Get unique list of IP addresses
        List<String> allIps = new ArrayList<>();
        for (LogEntry log : recentLogs) {
            if (!allIps.contains(log.getIpAddress())) {
                allIps.add(log.getIpAddress());
            }
        }

        List<DetectionResult> results = new ArrayList<>();

        // Step 3: For each IP count how many DISTINCT endpoints it hit
        for (String ip : allIps) {

            List<String> distinctEndpoints = new ArrayList<>();

            for (LogEntry log : recentLogs) {
                if (log.getIpAddress().equals(ip) && log.getEndpoint() != null) {
                    if (!distinctEndpoints.contains(log.getEndpoint())) {
                        distinctEndpoints.add(log.getEndpoint());
                    }
                }
            }

            // Step 4: If 15 or more distinct endpoints, that is scanning
            if (distinctEndpoints.size() >= 15) {
                DetectionResult result = new DetectionResult();
                result.setRuleTriggered("ENDPOINT_SCAN");
                result.setSeverity("MEDIUM");
                result.setSourceIp(ip);
                result.setEventCount(distinctEndpoints.size());
                result.setTimeWindowMinutes(3);
                result.setDescription("IP " + ip + " hit " + distinctEndpoints.size() + " distinct endpoints in 3 minutes. Possible reconnaissance.");
                result.setDetectedAt(LocalDateTime.now());
                detectionResultRepo.save(result);
                results.add(result);
            }
        }

        return results;
    }
}