package com.example.SentinelAPI.Service;


import com.example.SentinelAPI.Dto.LogEntryRequest;
import com.example.SentinelAPI.Entity.LogEntry;
import com.example.SentinelAPI.Repository.LogEntryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogEntryService {

    private final LogEntryRepo logEntryRepository;

    public LogEntry saveLog(LogEntryRequest request) {
        LogEntry entry = new LogEntry();
        entry.setIpAddress(request.getIpAddress());
        entry.setUserId(request.getUserId());
        entry.setEndpoint(request.getEndpoint());
        entry.setHttpMethod(request.getHttpMethod());
        entry.setStatusCode(request.getStatusCode());
        entry.setRequestBody(request.getRequestBody());
        entry.setTimestamp(LocalDateTime.now());
        return logEntryRepository.save(entry);
    }

    public List<LogEntry> getLogs(String ip) {
        if (ip != null) {
            return logEntryRepository.findByIpAddress(ip);
        }
        return logEntryRepository.findAll();
    }
}