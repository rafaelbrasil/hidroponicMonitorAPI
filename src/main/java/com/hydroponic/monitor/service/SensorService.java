package com.hydroponic.monitor.service;
import com.hydroponic.monitor.dto.SensorDto;
import com.hydroponic.monitor.model.HydroponicSystem;
import com.hydroponic.monitor.model.Sensor;
import com.hydroponic.monitor.repository.HydroponicSystemRepository;
import com.hydroponic.monitor.repository.SensorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class SensorService {
    private final SensorRepository sensorRepository;
    private final HydroponicSystemRepository systemRepository;
    public List<SensorDto> getBySystemId(Long systemId) {
        return sensorRepository.findByHydroponicSystemId(systemId)
            .stream().map(this::toDto).collect(Collectors.toList());
    }
    public SensorDto getById(Long id) {
        return toDto(findById(id));
    }
    public SensorDto create(SensorDto dto) {
        HydroponicSystem system = systemRepository.findById(dto.getSystemId())
            .orElseThrow(() -> new EntityNotFoundException("System not found: " + dto.getSystemId()));
        Sensor sensor = fromDto(dto, system);
        return toDto(sensorRepository.save(sensor));
    }
    public SensorDto update(Long id, SensorDto dto) {
        Sensor sensor = findById(id);
        sensor.setName(dto.getName());
        sensor.setType(dto.getType());
        sensor.setUnit(dto.getUnit());
        sensor.setMinValue(dto.getMinValue());
        sensor.setMaxValue(dto.getMaxValue());
        sensor.setWarningMin(dto.getWarningMin());
        sensor.setWarningMax(dto.getWarningMax());
        if (dto.getEnabled() != null) sensor.setEnabled(dto.getEnabled());
        return toDto(sensorRepository.save(sensor));
    }
    public void delete(Long id) {
        sensorRepository.deleteById(id);
    }
    private Sensor findById(Long id) {
        return sensorRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Sensor not found: " + id));
    }
    private Sensor fromDto(SensorDto dto, HydroponicSystem system) {
        Sensor s = new Sensor();
        s.setName(dto.getName());
        s.setType(dto.getType());
        s.setUnit(dto.getUnit());
        s.setMinValue(dto.getMinValue());
        s.setMaxValue(dto.getMaxValue());
        s.setWarningMin(dto.getWarningMin());
        s.setWarningMax(dto.getWarningMax());
        s.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        s.setHydroponicSystem(system);
        return s;
    }
    public SensorDto toDto(Sensor s) {
        return SensorDto.builder()
            .id(s.getId()).name(s.getName()).type(s.getType())
            .unit(s.getUnit()).minValue(s.getMinValue()).maxValue(s.getMaxValue())
            .warningMin(s.getWarningMin()).warningMax(s.getWarningMax())
            .enabled(s.getEnabled())
            .systemId(s.getHydroponicSystem().getId()).build();
    }
}
