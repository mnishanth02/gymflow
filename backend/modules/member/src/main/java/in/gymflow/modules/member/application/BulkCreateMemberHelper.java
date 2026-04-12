package in.gymflow.modules.member.application;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;

@Service
class BulkCreateMemberHelper {

	private final MemberRepository memberRepository;

	BulkCreateMemberHelper(MemberRepository memberRepository) {
		this.memberRepository = memberRepository;
	}

	Member createMember(UUID organizationId, String fullName, String email, String phoneNumber,
			MemberStatus status, String memberCode, UUID importSessionId, Set<String> existingCodes) {
		Member member = new Member();
		member.setId(UUID.randomUUID());
		member.setOrganizationId(organizationId);
		member.setMemberCode(memberCode != null ? memberCode : this.generateMemberCode(organizationId, existingCodes));
		member.setCheckInIdentity(UUID.randomUUID().toString());
		member.setFullName(fullName);
		member.setEmail(email);
		member.setPhoneNumber(phoneNumber);
		member.setStatus(status != null ? status : MemberStatus.ACTIVE);
		member.setProfilePhotoObjectKey(null);
		member.setImportSessionId(importSessionId);
		return member;
	}

	private String generateMemberCode(UUID organizationId, Set<String> existingCodes) {
		for (int attempt = 0; attempt < 10; attempt++) {
			String candidate = "MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
			if (!existingCodes.contains(candidate)
					&& !this.memberRepository.existsByOrganizationIdAndMemberCode(organizationId, candidate)) {
				existingCodes.add(candidate);
				return candidate;
			}
		}
		throw new IllegalStateException("Unable to allocate a unique member code after 10 attempts");
	}

}
