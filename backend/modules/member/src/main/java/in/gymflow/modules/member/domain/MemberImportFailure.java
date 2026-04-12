package in.gymflow.modules.member.domain;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "member_import_failures")
public class MemberImportFailure {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID importSessionId;

	@Column(nullable = false)
	private int rowNumber;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false, columnDefinition = "jsonb")
	private Map<String, String> rawData;

	private String fieldName;

	@Column(nullable = false)
	private String errorCode;

	@Column(nullable = false)
	private String errorDetail;

	@Column(nullable = false)
	private Instant createdAt;

}
