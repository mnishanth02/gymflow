package in.gymflow.modules.member.domain;

import java.time.Instant;
import java.util.UUID;

import in.gymflow.tenancy.OrganizationScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "member_import_sessions")
public class MemberImportSession extends OrganizationScopedEntity {

	@Column(nullable = false)
	private UUID idempotencyKey;

	@Column(nullable = false)
	private String fileName;

	@Column(nullable = false)
	private long fileSizeBytes;

	@Column(nullable = false)
	private String fileHash;

	@Column(nullable = false)
	private int totalRows;

	@Column(nullable = false)
	private int processedRows;

	@Column(nullable = false)
	private int succeededRows;

	@Column(nullable = false)
	private int failedRows;

	@Column(nullable = false)
	private int skippedRows;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ImportStatus status = ImportStatus.VALIDATING;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private DuplicateHandling duplicateHandling = DuplicateHandling.REJECT;

	@Column(nullable = false)
	private boolean validateOnly;

	@Column(nullable = false)
	private UUID initiatedBy;

	private String errorMessage;

	private Instant completedAt;

	public void markProcessing() {
		this.status = ImportStatus.PROCESSING;
	}

	public void markCompleted() {
		this.status = (this.failedRows > 0 || this.skippedRows > 0)
				? ImportStatus.COMPLETED_WITH_FAILURES
				: ImportStatus.COMPLETED;
		this.completedAt = Instant.now();
	}

	public void markValidated() {
		this.status = ImportStatus.VALIDATED;
		this.completedAt = Instant.now();
	}

	public void markFailed(String reason) {
		this.status = ImportStatus.FAILED;
		this.errorMessage = reason;
		this.completedAt = Instant.now();
	}

}
