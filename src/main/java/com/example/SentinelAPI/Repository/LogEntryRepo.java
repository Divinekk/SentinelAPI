package com.example.SentinelAPI.Repository;

import com.example.SentinelAPI.Entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LogEntryRepo extends JpaRepository <LogEntry, Long> {
    List<LogEntry> findByIpAddress(String ipAddress);
    List<LogEntry> findByTimestampAfter(LocalDateTime timestamp);
}

