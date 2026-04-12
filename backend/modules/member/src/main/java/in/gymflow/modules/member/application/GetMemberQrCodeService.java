package in.gymflow.modules.member.application;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import in.gymflow.modules.member.domain.Member;
import in.gymflow.modules.member.infra.MemberRepository;
import in.gymflow.tenancy.RequiredOrganizationScopeResolver;

@Service
public class GetMemberQrCodeService {

	private final MemberRepository memberRepository;

	private final RequiredOrganizationScopeResolver requiredOrganizationScopeResolver;

	private final ObjectMapper objectMapper;

	private final MemberProperties memberProperties;

	public GetMemberQrCodeService(
			MemberRepository memberRepository,
			RequiredOrganizationScopeResolver requiredOrganizationScopeResolver,
			ObjectMapper objectMapper,
			MemberProperties memberProperties) {
		this.memberRepository = memberRepository;
		this.requiredOrganizationScopeResolver = requiredOrganizationScopeResolver;
		this.objectMapper = objectMapper;
		this.memberProperties = memberProperties;
	}

	@Transactional(readOnly = true)
	public byte[] handle(UUID memberId) {
		UUID organizationId = this.requiredOrganizationScopeResolver.resolve();
		Member member = this.memberRepository.findByIdAndOrganizationId(memberId, organizationId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Member '" + memberId + "' was not found in this organization"));

		String token = this.createSignedPayload(member, organizationId);
		try {
			BitMatrix matrix = new QRCodeWriter().encode(
					token,
					BarcodeFormat.QR_CODE,
					this.memberProperties.getQr().getSize(),
					this.memberProperties.getQr().getSize());
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
			return outputStream.toByteArray();
		}
		catch (WriterException | java.io.IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to render member QR code", exception);
		}
	}

	private String createSignedPayload(Member member, UUID organizationId) {
		Instant issuedAt = Instant.now();
		Instant expiresAt = issuedAt.plus(this.memberProperties.getQr().getTtl());
		Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("sub", "member-qr");
		payload.put("organizationId", organizationId.toString());
		payload.put("memberRef", this.hmac(organizationId + ":" + member.getCheckInIdentity()));
		payload.put("jti", UUID.randomUUID().toString());
		payload.put("iat", issuedAt.getEpochSecond());
		payload.put("exp", expiresAt.getEpochSecond());
		payload.put("v", 1);

		String encodedHeader = this.encodeJson(header);
		String encodedPayload = this.encodeJson(payload);
		String signingInput = encodedHeader + "." + encodedPayload;
		return signingInput + "." + this.sign(signingInput);
	}

	private String encodeJson(Map<String, Object> value) {
		try {
			return Base64.getUrlEncoder()
				.withoutPadding()
				.encodeToString(this.objectMapper.writeValueAsBytes(value));
		}
		catch (JacksonException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize member QR payload", exception);
		}
	}

	private String sign(String signingInput) {
		return this.hmac(signingInput);
	}

	private String hmac(String value) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(
					this.memberProperties.getQr().getSigningSecret().getBytes(StandardCharsets.UTF_8),
					"HmacSHA256"));
			return Base64.getUrlEncoder()
				.withoutPadding()
				.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
		}
		catch (Exception exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to sign member QR payload", exception);
		}
	}

}
