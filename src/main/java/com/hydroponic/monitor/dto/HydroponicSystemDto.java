package com.hydroponic.monitor.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HydroponicSystemDto {
    private Long id;
    private String name;
    private String description;
    private String location;
    private LocalDateTime createdAt;
}
