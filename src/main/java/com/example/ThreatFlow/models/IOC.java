package com.example.ThreatFlow.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * IOC (Indicator of Compromise) Entity
 * Represents threat intelligence indicators such as IP addresses and domains
 */
@Entity
@Table(name = "iocs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IOC {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String indicator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IOCType type; // IP_ADDRESS, DOMAIN

    @Column(nullable = false)
    private String source; // AbuseIPDB, AlienVault

    @Column(nullable = false)
    private Integer severityScore; // 0-100

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(nullable = false)
    private Integer reportCount = 0;

    @Column(length = 500)
    private String lastReportedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum IOCType {
        IP_ADDRESS,
        DOMAIN
    }
}
