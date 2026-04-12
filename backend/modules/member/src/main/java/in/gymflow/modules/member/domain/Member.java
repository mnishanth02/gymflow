package in.gymflow.modules.member.domain;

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
@Table(name = "members")
public class Member extends OrganizationScopedEntity {

	@Column(nullable = false)
	private String memberCode;

	@Column(nullable = false)
	private String checkInIdentity;

	@Column(nullable = false)
	private String fullName;

	@Column
	private String email;

	@Column(nullable = false)
	private String phoneNumber;

	@Column(length = 512)
	private String profilePhotoObjectKey;

	private UUID importSessionId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MemberStatus status = MemberStatus.ACTIVE;

}
