package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.common.audit.AuditLogService;
import in.gymflow.modules.member.domain.MemberTag;
import in.gymflow.modules.member.infra.MemberTagRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.security.CurrentUserProvider;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class UpdateMemberTagServiceTests {

	@Mock
	private MemberTagRepository memberTagRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	@Mock
	private AuditLogService auditLogService;

	@Mock
	private CurrentUserProvider currentUserProvider;

	@Mock
	private CurrentUserAccountResolver currentUserAccountResolver;

	private UpdateMemberTagService updateMemberTagService;

	@BeforeEach
	void setUp() {
		this.updateMemberTagService = new UpdateMemberTagService(
				this.memberTagRepository,
				this.requiredOrganizationScopeResolver,
				this.auditLogService,
				this.currentUserProvider,
				this.currentUserAccountResolver);
	}

	@Test
	void keepsOriginalArchivedTimestampWhenTagIsAlreadyArchived() {
		UUID organizationId = UUID.randomUUID();
		UUID tagId = UUID.randomUUID();
		Instant archivedAt = Instant.parse("2026-04-12T09:30:00Z");
		MemberTag tag = new MemberTag();
		tag.setId(tagId);
		tag.setOrganizationId(organizationId);
		tag.setName("vip");
		tag.setArchivedAt(archivedAt);

		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberTagRepository.findByIdAndOrganizationIdForUpdate(tagId, organizationId)).thenReturn(Optional.of(tag));
		when(this.memberTagRepository.saveAndFlush(tag)).thenReturn(tag);

		MemberTag updated = this.updateMemberTagService.handle(tagId, null, true);

		assertThat(updated.getArchivedAt()).isEqualTo(archivedAt);
		verify(this.auditLogService, never()).record(org.mockito.ArgumentMatchers.any());
	}
}
