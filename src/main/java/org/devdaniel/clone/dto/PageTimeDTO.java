package org.devdaniel.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageTimeDTO {
    private String page;
    private Integer timeSpent; // em segundos
    private String username;
    private String sessionId;
    private String userAgent;
    private String ipAddress;
}
