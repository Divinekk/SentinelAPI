package com.example.SentinelAPI.Controller;

import com.example.SentinelAPI.Entity.DetectionResult;
import com.example.SentinelAPI.Repository.DetectionResultRepo;
import com.example.SentinelAPI.Service.BruteForceDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DetectionController {

    private final BruteForceDetectionService bruteForceDetectionService;
    private final DetectionResultRepo detectionResultRepo;

    @PostMapping("/detect/brute-force")
    public ResponseEntity<List<DetectionResult>> detectBruteForce() {
        return ResponseEntity.ok(bruteForceDetectionService.detect());
    }

    @GetMapping("/detections")
    public ResponseEntity<List<DetectionResult>> getAllDetections() {
        return ResponseEntity.ok(detectionResultRepo.findAll());
    }
}