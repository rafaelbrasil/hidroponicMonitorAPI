package com.hydroponic.monitor.service;
import com.hydroponic.monitor.dto.HydroponicSystemDto;
import com.hydroponic.monitor.model.HydroponicSystem;
import com.hydroponic.monitor.repository.HydroponicSystemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class HydroponicSystemService {
    private final HydroponicSystemRepository repository;
    public List<HydroponicSystemDto> getAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    public HydroponicSystemDto getById(Long id) {
        return toDto(findById(id));
    }
    public HydroponicSystemDto create(HydroponicSystemDto dto) {
        HydroponicSystem system = new HydroponicSystem();
        system.setName(dto.getName());
        system.setDescription(dto.getDescription());
        system.setLocation(dto.getLocation());
        system.setCreatedAt(LocalDateTime.now());
        return toDto(repository.save(system));
    }
    public HydroponicSystemDto update(Long id, HydroponicSystemDto dto) {
        HydroponicSystem system = findById(id);
        system.setName(dto.getName());
        system.setDescription(dto.getDescription());
        system.setLocation(dto.getLocation());
        return toDto(repository.save(system));
    }
    public void delete(Long id) {
        repository.deleteById(id);
    }
    private HydroponicSystem findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("System not found: " + id));
    }
    private HydroponicSystemDto toDto(HydroponicSystem s) {
        return HydroponicSystemDto.builder()
            .id(s.getId()).name(s.getName())
            .description(s.getDescription())
            .location(s.getLocation())
            .createdAt(s.getCreatedAt()).build();
    }
}
