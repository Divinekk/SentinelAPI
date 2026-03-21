# 🛡️ SentinelAPI

A research-backed API security monitoring tool built with Spring Boot, detecting OWASP Top 10 API attack patterns in real time and generating structured incident reports.

---

## 🎯 Overview

SentinelAPI is a security engineering project that ingests API access logs, applies configurable detection rules for known attack patterns, and produces formal incident reports — the detection layer that sits alongside a secure API like Vault-API.

This project completes the three-layer security narrative:

- **Thesis** — identified cryptographic vulnerabilities in Nigerian banking APIs
- **Vault-API** — implemented the defenses (BCrypt, AES-256-GCM, BOLA prevention)
- **SentinelAPI** — detects attacks against those defenses in real time

This is not a SIEM. It is an application-layer detection tool built from scratch to demonstrate that detection logic is engineered, not just configured.

---

## ✨ What It Detects

| Rule | OWASP Reference | Threshold | Severity |
|------|----------------|-----------|----------|
| Brute Force | API4 — Rate Limiting | 10 failed requests from same IP in 5 min | HIGH |
| BOLA Enumeration | API1 — Broken Object Level Authorization | Same user hits 5+ distinct account IDs in 2 min | HIGH |
| Endpoint Scanning | API9 — Improper Inventory Management | Same IP hits 15+ distinct endpoints in 3 min | MEDIUM |
| SQL Injection | API8 — Security Misconfiguration | Known SQLi patterns in request URL or body | HIGH |

---

## 🔧 Tech Stack

- Java 17
- Spring Boot 3
- Spring Data JPA
- MySQL
- Lombok
- JUnit + Mockito

---

## 🔐 Detection Logic

**Brute Force (OWASP API4)**
Queries log entries for same IP address generating 10+ failed responses within a 5-minute window. Directly connected to thesis finding: BCrypt cost factor 12 means each password check takes ~400ms. The detection fires after attempt 10 — before an attacker can make meaningful progress against a properly hardened hash.

**BOLA Enumeration (OWASP API1)**
Tracks authenticated users accessing multiple distinct account ID endpoints in a short window. Normal users access their own account. Five distinct IDs in two minutes is enumeration. This mirrors the BOLA prevention logic in Vault-API — one project prevents it, this one detects attempts.

**Endpoint Scanning (OWASP API9)**
Flags reconnaissance behaviour: a single IP hitting 15+ distinct endpoints in 3 minutes indicates an attacker mapping the API surface before launching a targeted attack.

**SQL Injection (OWASP API8)**
Pattern-based detection against request URLs and bodies. Catches known payloads: single quotes, UNION, SELECT, DROP, OR 1=1, comment sequences. Not exhaustive — production would use a WAF — but demonstrates understanding of the attack class.

---

## 🚀 Getting Started

**Prerequisites**
- Java 17
- Maven
- MySQL 8+

**Setup**
```bash
git clone https://github.com/Divinekk/SentinelAPI.git
cd SentinelAPI
```

Create database:
```sql
CREATE DATABASE sentinel_db;
```

Configure `application.yml` with your database credentials, then:

```bash
mvn clean install
mvn spring-boot:run
```

---

## 🔄 API Endpoints

**Log Ingestion**
```
POST   /api/logs              Submit a single log entry
POST   /api/logs/bulk         Submit multiple log entries
GET    /api/logs              Retrieve all logs
GET    /api/logs?ip={ip}      Filter logs by IP address
```

**Detection**
```
POST   /api/detect/brute-force     Run brute force detection rule
POST   /api/detect/bola            Run BOLA enumeration detection rule
POST   /api/detect/scan            Run endpoint scanning detection rule
POST   /api/detect/sqli            Run SQL injection detection rule
POST   /api/detect/all             Run all four rules, return combined results
GET    /api/detections             Retrieve all detection results
GET    /api/detections/summary     Total counts by severity and rule
```

**Incident Reports**
```
POST   /api/reports/generate/{detectionId}    Generate report from detection
GET    /api/reports                           Retrieve all reports
GET    /api/reports/{id}                      Retrieve single report
GET    /api/reports?severity=HIGH             Filter by severity
PATCH  /api/reports/{id}/close               Close an incident report
GET    /api/reports/summary                   Open vs closed, most common rule
```

---

## 📊 Data Model

**LogEntry Fields**
- `id` — Auto-generated primary key
- `ipAddress` — Source IP of the request
- `userId` — Authenticated user ID (nullable for unauthenticated requests)
- `endpoint` — API endpoint hit
- `httpMethod` — GET, POST, PUT, DELETE
- `statusCode` — HTTP response code
- `requestBody` — Request payload (used for SQLi detection)
- `timestamp` — When the request occurred

**DetectionResult Fields**
- `id` — Auto-generated primary key
- `ruleTriggered` — Which detection rule fired
- `severity` — HIGH or MEDIUM
- `sourceIp` — IP address that triggered the rule
- `eventCount` — Number of events in the detection window
- `timeWindowMinutes` — Detection window used
- `description` — Human-readable summary of what was detected
- `detectedAt` — When the detection fired

**IncidentReport Fields**
- `id` — Auto-generated primary key
- `title` — Report title
- `severity` — HIGH or MEDIUM
- `ruleTriggered` — Rule that generated this report
- `sourceIp` — Attacker IP
- `summary` — What happened
- `recommendation` — Remediation steps
- `status` — OPEN or CLOSED
- `detectedAt` — Timestamp of original detection

---

## 🧪 Testing

```bash
mvn test
```

Includes:
- Unit tests for all four detection services
- Threshold boundary tests (fires at limit, not below)
- Distinct ID counting for BOLA detection
- SQLi pattern matching coverage
- Integration tests: log ingestion → detection → report generation
- 40%+ overall coverage, 80%+ on detection services

---

## 📈 Security Concepts Demonstrated

- Brute Force Detection (OWASP API4)
- BOLA Enumeration Detection (OWASP API1)
- Reconnaissance Detection (OWASP API9)
- SQL Injection Pattern Matching (OWASP API8)
- Structured Incident Reporting
- Detection Rule Threshold Design
- False Positive Analysis

---

## 🔗 Connection to Thesis Research

This project implements the detection layer for vulnerabilities documented in:

**"Cryptanalysis of Cryptographic Algorithms in Nigerian Banking Security"**
University of Debrecen, 2025. Best Presenter, TDK Research Conference.

The brute force detection threshold is derived directly from the BCrypt cost factor analysis. At cost factor 12, each hash check takes ~400ms. An attacker attempting automated credential stuffing generates detectable patterns before making meaningful progress — the detection window is calibrated to that math.

---

## 📌 Limitations and Future Work

- Detection runs on-demand, not in real time. Production would stream logs via Kafka.
- SQLi detection is pattern-based, not semantic. Encoding tricks can bypass it.
- No authentication on detection endpoints. Production would lock these down.
- Single-node only. Distributed detection across multiple instances not implemented.
- Future: machine learning anomaly detection for behavioural analysis.

---

## Related Projects

**[Vault-API](https://github.com/Divinekk/Vault-API)**
The API this tool monitors. BCrypt cost 12, AES-256-GCM, BOLA prevention.

**[Nigerian-Fintech-Security-Analysis](https://github.com/Divinekk/Nigerian-Fintech-Security-Analysis)**
Research repository with full thesis, case studies, and vulnerability analysis.

**[ThreatLens](https://github.com/Divinekk/ThreatLens)**
Hands-on SIEM exercise using Elastic Security. Log analysis, dashboards, triage report.

---

## About

Spring Boot API security monitoring tool detecting OWASP Top 10 API attack patterns and generating structured incident reports.

---

Divine Ogbonna
[GitHub](https://github.com/Divinekk) | [LinkedIn](https://www.linkedin.com/in/ogbonna-divine-a81453242/) | [Medium](https://medium.com/@divine.ogbonna.chisom)
