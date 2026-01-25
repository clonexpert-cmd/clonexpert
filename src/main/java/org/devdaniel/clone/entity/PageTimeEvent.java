package org.devdaniel.clone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "page_time_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageTimeEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String page;

    @Column(nullable = false)
    private Integer timeSpent; // em segundos

    @Column(nullable = true)
    private String username;

    @Column(nullable = true)
    private String sessionId;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @Column(nullable = true)
    private String userAgent;

    @Column(nullable = true)
    private String ipAddress;

    @Column(nullable = true)
    private String device; // mobile, desktop, tablet

    @Column(nullable = true)
    private String browser; // chrome, firefox, safari, etc

    @Column(nullable = true)
    private String operatingSystem; // windows, mac, linux, android, ios

    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }
}
