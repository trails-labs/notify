package com.money.trails.notify.service;

import com.money.trails.notify.model.AuditLog;
import com.money.trails.notify.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(AuditLog auditLog) {
        auditLogRepository.save(auditLog);
    }
}