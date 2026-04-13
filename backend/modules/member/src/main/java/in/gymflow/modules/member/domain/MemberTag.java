package in.gymflow.modules.member.domain;

import java.time.Instant;

import in.gymflow.tenancy.OrganizationScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "member_tags")
public class MemberTag extends OrganizationScopedEntity {

	@Column(nullable = false, length = 80)
	private String name;

	@Column
	private Instant archivedAt;

	public boolean isArchived() {
		return this.archivedAt != null;
	}

}
