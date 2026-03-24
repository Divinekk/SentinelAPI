package com.example.SentinelAPI.Repository;

import com.example.SentinelAPI.Entity.IncidentReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentReportRepo extends JpaRepository <IncidentReport, Long>{

    List<IncidentReport> findBySeverity(String severity);
}
