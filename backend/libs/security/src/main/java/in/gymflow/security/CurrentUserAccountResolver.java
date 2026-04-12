package in.gymflow.security;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserAccountResolver {

	private final CurrentUserProvider currentUserProvider;

	private final EntityManager entityManager;

	public CurrentUserAccountResolver(CurrentUserProvider currentUserProvider, EntityManager entityManager) {
		this.currentUserProvider = currentUserProvider;
		this.entityManager = entityManager;
	}

	public Optional<UUID> currentUserAccountId() {
		return this.currentUserProvider.currentSubject()
			.flatMap(this::findUserAccountIdByExternalSubject);
	}

	private Optional<UUID> findUserAccountIdByExternalSubject(String externalSubject) {
		List<?> results = this.entityManager.createNativeQuery("""
				select id
				from user_accounts
				where external_subject = :externalSubject
				""")
			.setParameter("externalSubject", externalSubject)
			.getResultList();

		if (results.isEmpty()) {
			return Optional.empty();
		}

		Object result = results.getFirst();
		if (result instanceof UUID uuid) {
			return Optional.of(uuid);
		}

		return Optional.of(UUID.fromString(result.toString()));
	}

}
