package com.hydroponic.monitor.controller;
import com.hydroponic.monitor.dto.SensorReadingDto;
import com.hydroponic.monitor.service.SensorReadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SensorReadingController {
    private final SensorReadingService readingService;
    @GetMapping("/sensors/{sensorId}/readings")
    public ResponseEntity<List<SensorReadingDto>> getReadings(@PathVariable Long sensorId) {
        return ResponseEntity.ok(readingService.getReadingsBySensor(sensorId));
    }
    @GetMapping("/systems/{systemId}/readings/latest")
    public ResponseEntity<List<SensorReadingDto>> getLatestBySystem(@PathVariable Long systemId) {
        return ResponseEntity.ok(readingService.getLatestBySystem(systemId));
    }
    @PostMapping("/sensors/{sensorId}/readings")
    public ResponseEntity<SensorReadingDto> addReading(
            @PathVariable Long sensorId,
            @RequestBody Map<String, Double> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(readingService.addReading(sensorId, body.get("value")));
    }
}
