package com.example.SentinelAPI.Service;

import com.example.SentinelAPI.Entity.DetectionResult;
import com.example.SentinelAPI.Entity.IncidentReport;
import com.example.SentinelAPI.Repository.DetectionResultRepo;
import com.example.SentinelAPI.Repository.IncidentReportRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IncidentReportService {

    private final DetectionResultRepo detectionResultRepo;
    private final IncidentReportRepo incidentReportRepo;

    public IncidentReport generateFromDetection(Long detectionId) {

        // Step 1: Find the detection by ID
        Optional<DetectionResult> optional = detectionResultRepo.findById(detectionId);

        if (optional.isEmpty()) {
            throw new RuntimeException("Detection not found with id: " + detectionId);
        }

        DetectionResult detection = optional.get();

        // Step 2: Create a report from it
        IncidentReport report = new IncidentReport();
        report.setTitle("Incident: " + detection.getRuleTriggered() + " from " + detection.getSourceIp());
        report.setSeverity(detection.getSeverity());
        report.setRuleTriggered(detection.getRuleTriggered());
        report.setSourceIp(detection.getSourceIp());
        report.setSummary(detection.getDescription());
        report.setStatus("OPEN");

        // Step 3: Set recommendation based on rule type
        if (detection.getRuleTriggered().equals("BRUTE_FORCE")) {
            report.setRecommendation("Block IP at firewall. Investigate whether any login attempts succeeded. Check if targeted account has elevated privileges.");
        } else if (detection.getRuleTriggered().equals("BOLA_ENUMERATION")) {
            report.setRecommendation("Investigate user account for compromise. Review access logs. Enforce ownership checks at service layer.");
        } else if (detection.getRuleTriggered().equals("ENDPOINT_SCAN")) {
            report.setRecommendation("Block IP at firewall. Review which endpoints were discovered. Check if any sensitive endpoints were exposed.");
        } else if (detection.getRuleTriggered().equals("SQL_INJECTION")) {
            report.setRecommendation("Immediate escalation. Review input validation on affected endpoint. Check database logs for successful injection.");
        } else {
            report.setRecommendation("Investigate and escalate as needed.");
        }

        // Step 4: Save and return
        return incidentReportRepo.save(report);
    }

    public List<IncidentReport> getAllReports() {
        return incidentReportRepo.findAll();
    }

    public Optional<IncidentReport> getReportById(Long id) {
        return incidentReportRepo.findById(id);
    }

    public List<IncidentReport> getReportsBySeverity(String severity) {
        return incidentReportRepo.findBySeverity(severity);
    }
}