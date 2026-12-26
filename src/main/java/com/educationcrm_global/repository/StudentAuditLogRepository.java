package com.educationcrm_global.repository;

import com.educationcrm_global.entity.StudentAuditLog;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Repository
public interface StudentAuditLogRepository extends JpaRepository<StudentAuditLog, UUID> {
    Page<StudentAuditLog> findByStudent_IdOrderByCreatedAtDesc(UUID studentId, Pageable pageable);
    Page<StudentAuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            String entityType, UUID entityId, Pageable pageable);
    Page<StudentAuditLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
            Instant from, Instant to, Pageable pageable);
}
