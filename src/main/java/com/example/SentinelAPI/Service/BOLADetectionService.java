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
public class BOLADetectionService {

    private final LogEntryRepo logEntryRepo;
    private final DetectionResultRepo detectionResultRepo;

    public List<DetectionResult> detect() {

        // Step 1: Get logs from the last 60 minutes
        LocalDateTime twoMinutesAgo = LocalDateTime.now().minusMinutes(60);
        List<LogEntry> recentLogs = logEntryRepo.findByTimestampAfter(twoMinutesAgo);

        // Step 2: Collect all unique userIds from those logs
        List<String> allUserIds = new ArrayList<>();
        for (LogEntry log : recentLogs) {
            if (log.getUserId() != null && !allUserIds.contains(log.getUserId())) {
                allUserIds.add(log.getUserId());
            }
        }

        List<DetectionResult> results = new ArrayList<>();

        // Step 3: For each userId, find how many DIFFERENT account IDs they accessed
        for (String userId : allUserIds) {

            List<String> distinctAccountIds = new ArrayList<>();

            for (LogEntry log : recentLogs) {

                // Only look at this user's logs that hit an account endpoint
                if (userId.equals(log.getUserId())
                        && log.getEndpoint() != null
                        && log.getEndpoint().contains("/accounts/")) {

                    // Grab the account ID from the end of the URL
                    // Example: /api/accounts/7 → we extract "7"
                    String accountId = log.getEndpoint()
                            .substring(log.getEndpoint().lastIndexOf("/") + 1);

                    // Only add it if we have not seen it before
                    if (!distinctAccountIds.contains(accountId)) {
                        distinctAccountIds.add(accountId);
                    }
                }
            }

            // Step 4: If this user hit 5 or more different account IDs, that is BOLA
            if (distinctAccountIds.size() >= 5) {
                DetectionResult result = new DetectionResult();
                result.setRuleTriggered("BOLA_ENUMERATION");
                result.setSeverity("HIGH");
                result.setSourceIp(userId);
                result.setEventCount(distinctAccountIds.size());
                result.setTimeWindowMinutes(60);
                result.setDescription("User " + userId + " accessed "
                        + distinctAccountIds.size()
                        + " distinct account IDs in 60 minutes. Possible BOLA enumeration.");
                result.setDetectedAt(LocalDateTime.now());
                detectionResultRepo.save(result);
                results.add(result);
            }
        }

        return results;
    }
}