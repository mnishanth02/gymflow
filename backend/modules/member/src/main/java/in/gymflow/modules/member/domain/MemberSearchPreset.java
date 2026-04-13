package in.gymflow.modules.member.domain;

import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import in.gymflow.tenancy.OrganizationScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "member_search_presets")
public class MemberSearchPreset extends OrganizationScopedEntity {

	@Column(name = "user_account_id", nullable = false)
	private UUID userAccountId;

	@Column(nullable = false, length = 120)
	private String name;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false, columnDefinition = "jsonb")
	private Map<String, Object> filters = Map.of();

	@Column(name = "schema_version", nullable = false)
	private int schemaVersion = 1;

}
