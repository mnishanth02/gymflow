package in.gymflow.modules.member.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import in.gymflow.tenancy.OrganizationScopedEntity;

@Getter
@Setter
@Entity
@Table(name = "member_bulk_actions")
public class MemberBulkAction extends OrganizationScopedEntity {

	@Column(name = "idempotency_key", nullable = false)
	private UUID idempotencyKey;

	@Column(name = "request_hash", nullable = false, length = 128)
	private String requestHash;

	@Enumerated(EnumType.STRING)
	@Column(name = "action_type", nullable = false, length = 40)
	private BulkMemberActionType actionType;

	@Column(name = "tag_id")
	private UUID tagId;

	@Column(name = "requested_count", nullable = false)
	private int requestedCount;

	@Column(name = "affected_count", nullable = false)
	private int affectedCount;

	@Column(name = "executed_by", nullable = false)
	private UUID executedBy;

}
