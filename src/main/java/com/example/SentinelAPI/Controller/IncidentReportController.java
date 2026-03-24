package com.example.SentinelAPI.Controller;

import com.example.SentinelAPI.Entity.IncidentReport;
import com.example.SentinelAPI.Service.IncidentReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class IncidentReportController {

    private final IncidentReportService incidentReportService;

    @PostMapping("/generate/{detectionId}")
    public ResponseEntity<IncidentReport> generateReport(@PathVariable Long detectionId) {
        return ResponseEntity.status(201).body(incidentReportService.generateFromDetection(detectionId));
    }

    @GetMapping
    public ResponseEntity<List<IncidentReport>> getAllReports(
            @RequestParam(required = false) String severity) {
        if (severity != null) {
            return ResponseEntity.ok(incidentReportService.getReportsBySeverity(severity));
        }
        return ResponseEntity.ok(incidentReportService.getAllReports());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentReport> getReportById(@PathVariable Long id) {
        return incidentReportService.getReportById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}