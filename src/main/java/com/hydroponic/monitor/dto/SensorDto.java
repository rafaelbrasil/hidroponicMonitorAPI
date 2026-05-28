package com.hydroponic.monitor.dto;
import com.hydroponic.monitor.model.SensorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SensorDto {
    private Long id;
    @NotBlank private String name;
    @NotNull  private SensorType type;
    private String unit;
    private Double minValue;
    private Double maxValue;
    private Double warningMin;
    private Double warningMax;
    private Boolean enabled;
    @NotNull private Long systemId;
}
