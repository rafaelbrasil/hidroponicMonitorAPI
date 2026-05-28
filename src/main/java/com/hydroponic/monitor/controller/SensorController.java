package com.hydroponic.monitor.controller;
import com.hydroponic.monitor.dto.SensorDto;
import com.hydroponic.monitor.service.SensorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SensorController {
    private final SensorService sensorService;
    @GetMapping("/systems/{systemId}/sensors")
    public ResponseEntity<List<SensorDto>> getBySystem(@PathVariable Long systemId) {
        return ResponseEntity.ok(sensorService.getBySystemId(systemId));
    }
    @GetMapping("/sensors/{id}")
    public ResponseEntity<SensorDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sensorService.getById(id));
    }
    @PostMapping("/sensors")
    public ResponseEntity<SensorDto> create(@Valid @RequestBody SensorDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sensorService.create(dto));
    }
    @PutMapping("/sensors/{id}")
    public ResponseEntity<SensorDto> update(@PathVariable Long id, @RequestBody SensorDto dto) {
        return ResponseEntity.ok(sensorService.update(id, dto));
    }
    @DeleteMapping("/sensors/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sensorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
