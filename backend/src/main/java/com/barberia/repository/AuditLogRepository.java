package com.barberia.repository;

import com.barberia.model.entity.AuditLog;
import com.barberia.model.enums.AuditEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEventTypeOrderByTimestampDesc(AuditEventType eventType);

    List<AuditLog> findByPrincipalEmailOrderByTimestampDesc(String principalEmail);

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    List<AuditLog> findByTimestampGreaterThanEqualOrderByTimestampDesc(ZonedDateTime since);
}
