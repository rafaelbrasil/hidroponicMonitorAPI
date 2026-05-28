package com.hydroponic.monitor.controller;
import com.hydroponic.monitor.dto.HydroponicSystemDto;
import com.hydroponic.monitor.service.HydroponicSystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/systems")
@RequiredArgsConstructor
public class HydroponicSystemController {
    private final HydroponicSystemService service;
    @GetMapping
    public ResponseEntity<List<HydroponicSystemDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    @GetMapping("/{id}")
    public ResponseEntity<HydroponicSystemDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    @PostMapping
    public ResponseEntity<HydroponicSystemDto> create(@RequestBody HydroponicSystemDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }
    @PutMapping("/{id}")
    public ResponseEntity<HydroponicSystemDto> update(@PathVariable Long id, @RequestBody HydroponicSystemDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
