package com.example.SentinelAPI.Repository;

import com.example.SentinelAPI.Entity.DetectionResult;
import com.example.SentinelAPI.Entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface DetectionResultRepo extends JpaRepository<DetectionResult, Long> {


}
