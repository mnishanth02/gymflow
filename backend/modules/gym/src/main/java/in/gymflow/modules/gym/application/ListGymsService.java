package in.gymflow.modules.gym.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.gymflow.modules.gym.domain.Gym;
import in.gymflow.modules.gym.infra.GymRepository;
import in.gymflow.tenancy.TenantContextHolder;

@Service
public class ListGymsService {

	private final GymRepository gymRepository;

	private final TenantContextHolder tenantContextHolder;

	public ListGymsService(GymRepository gymRepository, TenantContextHolder tenantContextHolder) {
		this.gymRepository = gymRepository;
		this.tenantContextHolder = tenantContextHolder;
	}

	@Transactional(readOnly = true)
	public List<GymSummary> handle() {
		return this.tenantContextHolder.getCurrentTenant()
			.map(tenantContext -> this.gymRepository.findAllByOrganizationIdOrderByNameAsc(tenantContext.organizationId()))
			.orElseGet(this.gymRepository::findAllByOrderByNameAsc)
			.stream()
			.map(this::toSummary)
			.toList();
	}

	private GymSummary toSummary(Gym gym) {
		return new GymSummary(
				gym.getId(),
				gym.getOrganizationId(),
				gym.getSlug(),
				gym.getName(),
				gym.getCity(),
				gym.getTimezone());
	}

}
