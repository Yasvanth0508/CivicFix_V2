package com.civicfix.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationZoneDTO {
    private Long id;
    
    @NotBlank(message = "Zone name is required")
    private String name;
    
    private String boundaries; // GeoJSON string
}
