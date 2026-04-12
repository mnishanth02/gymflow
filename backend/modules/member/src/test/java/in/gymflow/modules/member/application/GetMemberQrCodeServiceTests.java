package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.domain.MemberStatus;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@ExtendWith(MockitoExtension.class)
class GetMemberQrCodeServiceTests {

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private GetMemberQrCodeService getMemberQrCodeService;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		MemberProperties memberProperties = new MemberProperties();
		memberProperties.getQr().setSigningSecret("test-member-qr-signing-secret");
		memberProperties.getQr().setSize(256);
		this.getMemberQrCodeService = new GetMemberQrCodeService(
				this.memberRepository,
				this.requiredOrganizationScopeResolver,
				this.objectMapper,
				memberProperties);
	}

	@Test
	void returnsSignedQrPayloadWithoutRawCheckInIdentity() throws Exception {
		UUID organizationId = UUID.randomUUID();
		UUID memberId = UUID.randomUUID();
		Member member = new Member();
		member.setId(memberId);
		member.setOrganizationId(organizationId);
		member.setMemberCode("MBR-1A2B3C4D");
		member.setCheckInIdentity("raw-check-in-identity");
		member.setFullName("Jane Doe");
		member.setEmail("jane@example.com");
		member.setPhoneNumber("+919876543210");
		member.setStatus(MemberStatus.ACTIVE);

		when(this.requiredOrganizationScopeResolver.resolve()).thenReturn(organizationId);
		when(this.memberRepository.findByIdAndOrganizationId(memberId, organizationId)).thenReturn(Optional.of(member));

		byte[] qrBytes = this.getMemberQrCodeService.handle(memberId);

		BufferedImage image = ImageIO.read(new ByteArrayInputStream(qrBytes));
		String token = new MultiFormatReader().decode(new BinaryBitmap(
				new HybridBinarizer(new BufferedImageLuminanceSource(image)))).getText();
		String[] tokenParts = token.split("\\.");
		assertThat(tokenParts).hasSize(3);
		assertThat(token).doesNotContain(member.getCheckInIdentity());

		var payload = this.objectMapper.readValue(
				Base64.getUrlDecoder().decode(tokenParts[1]),
				new TypeReference<java.util.Map<String, Object>>() {
				});
		assertThat(payload)
			.containsEntry("sub", "member-qr")
			.containsEntry("organizationId", organizationId.toString())
			.containsKey("memberRef")
			.containsKey("jti")
			.doesNotContainKey("memberId")
			.doesNotContainKey("checkInIdentity");
	}

}
