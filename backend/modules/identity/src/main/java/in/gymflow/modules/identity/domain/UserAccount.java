package in.gymflow.modules.identity.domain;

import in.gymflow.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_accounts")
public class UserAccount extends BaseEntity {

	@Column(nullable = false, unique = true)
	private String externalSubject;

	@Column(nullable = false)
	private String email;

	@Column(nullable = false)
	private String displayName;

	@Column(nullable = false)
	private String status;

}
