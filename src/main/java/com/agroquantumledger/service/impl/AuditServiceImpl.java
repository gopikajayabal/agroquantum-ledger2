package com.agroquantumledger.service.impl;

import com.agroquantumledger.entity.AuditLog;
import com.agroquantumledger.repository.AuditLogRepository;
import com.agroquantumledger.service.AuditService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void log(String actorEmail, String action, String entityType, String entityId, String details) {
        AuditLog entry = AuditLog.builder()
                .actorEmail(actorEmail)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .build();
        auditLogRepository.save(entry);
    }

    @Override
    public List<AuditLog> recent() {
        return auditLogRepository.findTop50ByOrderByCreatedAtDesc();
    }
}
