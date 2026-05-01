package com.example.ThreatFlow.repositories;

import com.example.ThreatFlow.models.IOC;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * IOC Repository for database operations
 */
@Repository
public interface IOCRepository extends JpaRepository<IOC, Long> {

    /**
     * Find IOC by indicator value
     */
    Optional<IOC> findByIndicator(String indicator);

    /**
     * Find all IOCs by type
     */
    List<IOC> findByType(IOC.IOCType type);

    /**
     * Find all IOCs by source
     */
    List<IOC> findBySource(String source);

    /**
     * Find IOCs with severity score greater than or equal to threshold
     */
    @Query("SELECT i FROM IOC i WHERE i.severityScore >= :threshold AND i.isActive = true")
    List<IOC> findHighSeverityIOCs(@Param("threshold") Integer threshold);

    /**
     * Find IOCs created after a specific date
     */
    @Query("SELECT i FROM IOC i WHERE i.createdAt >= :date AND i.isActive = true ORDER BY i.createdAt DESC")
    List<IOC> findRecentIOCs(@Param("date") LocalDateTime date);

    /**
     * Find all active IOCs
     */
    List<IOC> findByIsActiveTrue();

    /**
     * Count IOCs by type
     */
    Long countByType(IOC.IOCType type);

    /**
     * Count IOCs by source
     */
    Long countBySource(String source);
}
