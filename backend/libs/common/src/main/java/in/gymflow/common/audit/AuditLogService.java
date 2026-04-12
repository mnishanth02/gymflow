package in.gymflow.common.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public AuditLog record(AuditEntry entry) {
		AuditLog auditLog = new AuditLog();
		auditLog.setOrganizationId(entry.organizationId());
		auditLog.setGymId(entry.gymId());
		auditLog.setActorUserAccountId(entry.actorUserAccountId());
		auditLog.setAction(entry.action());
		auditLog.setEntityType(entry.entityType());
		auditLog.setEntityId(entry.entityId());
		auditLog.setDetails(entry.details());
		return this.auditLogRepository.save(auditLog);
	}

}
