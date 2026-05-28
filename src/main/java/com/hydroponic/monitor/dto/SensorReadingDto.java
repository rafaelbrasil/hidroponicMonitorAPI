package com.hydroponic.monitor.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SensorReadingDto {
    private Long id;
    private Long sensorId;
    private String sensorName;
    private String sensorUnit;
    private Double value;
    private Double warningMin;
    private Double warningMax;
    private Double minValue;
    private Double maxValue;
    private LocalDateTime recordedAt;
}
