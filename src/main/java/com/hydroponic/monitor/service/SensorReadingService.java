package com.hydroponic.monitor.service;
import com.hydroponic.monitor.dto.SensorReadingDto;
import com.hydroponic.monitor.model.Sensor;
import com.hydroponic.monitor.model.SensorReading;
import com.hydroponic.monitor.repository.SensorReadingRepository;
import com.hydroponic.monitor.repository.SensorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class SensorReadingService {
    private final SensorReadingRepository readingRepository;
    private final SensorRepository sensorRepository;
    public List<SensorReadingDto> getReadingsBySensor(Long sensorId) {
        return readingRepository.findTop50BySensorIdOrderByRecordedAtDesc(sensorId)
            .stream().map(this::toDto).collect(Collectors.toList());
    }
    public List<SensorReadingDto> getLatestBySystem(Long systemId) {
        return readingRepository.findLatestReadingsForSystem(systemId)
            .stream().map(this::toDto).collect(Collectors.toList());
    }
    public SensorReadingDto addReading(Long sensorId, Double value) {
        Sensor sensor = sensorRepository.findById(sensorId)
            .orElseThrow(() -> new EntityNotFoundException("Sensor not found: " + sensorId));
        SensorReading reading = new SensorReading();
        reading.setSensor(sensor);
        reading.setValue(value);
        reading.setRecordedAt(LocalDateTime.now());
        return toDto(readingRepository.save(reading));
    }
    private SensorReadingDto toDto(SensorReading r) {
        Sensor s = r.getSensor();
        return SensorReadingDto.builder()
            .id(r.getId()).sensorId(s.getId())
            .sensorName(s.getName()).sensorUnit(s.getUnit())
            .value(r.getValue())
            .warningMin(s.getWarningMin()).warningMax(s.getWarningMax())
            .minValue(s.getMinValue()).maxValue(s.getMaxValue())
            .recordedAt(r.getRecordedAt()).build();
    }
}
