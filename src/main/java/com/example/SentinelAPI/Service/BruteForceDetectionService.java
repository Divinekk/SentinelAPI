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
public class BruteForceDetectionService {

    private final LogEntryRepo logEntryRepo;
    private final DetectionResultRepo detectionResultRepo;

    public List<DetectionResult> detect() {

        // Step 1: Get all logs from the last 60 minutes
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(60);
        List<LogEntry> recentLogs = logEntryRepo.findByTimestampAfter(fiveMinutesAgo);

        // Step 2: Get a unique list of all IP addresses in those logs
        List<String> allIps = new ArrayList<>();
        for (LogEntry log : recentLogs) {
            if (!allIps.contains(log.getIpAddress())) {
                allIps.add(log.getIpAddress());
            }
        }

        // Step 3: For each unique IP, count how many logs it has
        List<DetectionResult> results = new ArrayList<>();

        for (String ip : allIps) {
            int count = 0;
            for (LogEntry log : recentLogs) {
                if (log.getIpAddress().equals(ip)) {
                    count++;
                }
            }

            // Step 4: If count is 10 or more, this IP is suspicious
            if (count >= 10) {
                DetectionResult result = new DetectionResult();
                result.setRuleTriggered("BRUTE_FORCE");
                result.setSeverity("HIGH");
                result.setSourceIp(ip);
                result.setEventCount(count);
                result.setTimeWindowMinutes(60);
                result.setDescription("IP " + ip + " made " + count + " requests in 60 minutes");
                result.setDetectedAt(LocalDateTime.now());
                detectionResultRepo.save(result);
                results.add(result);
            }
        }

        // Step 5: Return everything that fired
        return results;
    }
}