package com.example.SentinelAPI.Controller;

import com.example.SentinelAPI.Entity.DetectionResult;
import com.example.SentinelAPI.Service.BruteForceDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/detect")
@RequiredArgsConstructor
public class DetectionController {

    private final BruteForceDetectionService bruteForceDetectionService;

    @PostMapping("/brute-force")
    public ResponseEntity<List<DetectionResult>> detectBruteForce() {
        return ResponseEntity.ok(bruteForceDetectionService.detect());
    }
}