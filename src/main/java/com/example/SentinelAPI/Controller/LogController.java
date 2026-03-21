package com.example.SentinelAPI.Controller;

import com.example.SentinelAPI.Dto.LogEntryRequest;
import com.example.SentinelAPI.Entity.LogEntry;
import com.example.SentinelAPI.Service.LogEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogController {


    private final LogEntryService logEntryService;

    @PostMapping("/logs")
    public ResponseEntity<LogEntry> saveLog(@Valid @RequestBody LogEntryRequest request) {
        return ResponseEntity.status(201).body(logEntryService.saveLog(request));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<LogEntry>> getLogs(@RequestParam(required = false) String ip) {
        return ResponseEntity.ok(logEntryService.getLogs(ip));
    }

}
