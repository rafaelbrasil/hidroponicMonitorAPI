package com.hydroponic.monitor.dto;
import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserDto {
    private Long id;
    private String username;
    /** Only set on create/update requests. Never returned in responses. */
    private String password;
    private String role;
}

