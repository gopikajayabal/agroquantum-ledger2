package com.agroquantumledger.service;

import com.agroquantumledger.entity.AuditLog;

import java.util.List;

public interface AuditService {
    void log(String actorEmail, String action, String entityType, String entityId, String details);
    List<AuditLog> recent();
}
