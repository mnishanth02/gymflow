package in.gymflow.modules.gym.infra;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import in.gymflow.modules.gym.domain.Gym;

public interface GymRepository extends JpaRepository<Gym, UUID> {

	List<Gym> findAllByOrderByNameAsc();

	List<Gym> findAllByOrganizationIdOrderByNameAsc(UUID organizationId);

}
