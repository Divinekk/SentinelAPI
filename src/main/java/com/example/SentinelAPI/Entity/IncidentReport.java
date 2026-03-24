package com.example.SentinelAPI.Entity;


import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "incident_reports")
public class IncidentReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String severity;
    private  String ruleTriggered;
    private String sourceIp;
    private String summary;
    private String recommendation;
    private String status;



}
