package org.devdaniel.clone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clone_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloneHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(nullable = false, length = 2048)
    private String siteUrl;

    @Column(nullable = false)
    private Integer depth;

    @Column(nullable = false)
    private Boolean allowExternal;

    @Column(nullable = false, length = 20)
    private String mode; // "static" ou "headless"

    @Column(nullable = false)
    private Integer creditsUsed;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(length = 500)
    private String status; // "SUCCESS", "FAILED", "IN_PROGRESS"

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = "IN_PROGRESS";
        }
    }
}
