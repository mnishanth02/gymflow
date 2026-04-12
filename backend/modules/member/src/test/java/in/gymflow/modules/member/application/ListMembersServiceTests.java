package in.gymflow.modules.member.application;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class ListMembersServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private ListMembersService listMembersService;

	@BeforeEach
	void setUp() {
		this.listMembersService = new ListMembersService(
				this.memberRepository,
				this.requiredOrganizationScopeResolver);
	}

	@Test
	void normalizesPhoneSearchQueriesBeforeRepositoryLookup() {
		UUID organizationId = UUID.randomUUID();
		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.searchByOrganizationId(organizationId, "+91 (98765) 43210", "+919876543210"))
			.thenReturn(List.of());

		this.listMembersService.handle("+91 (98765) 43210");

		verify(this.memberRepository).searchByOrganizationId(
				eq(organizationId),
				eq("+91 (98765) 43210"),
				eq("+919876543210"));
	}

}
