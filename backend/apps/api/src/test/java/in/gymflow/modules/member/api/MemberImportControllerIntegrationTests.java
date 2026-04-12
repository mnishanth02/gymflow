package in.gymflow.modules.member.api;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.web.context.WebApplicationContext;

import in.gymflow.ApiApplication;
import in.gymflow.modules.member.application.ProcessMemberImportService;
import in.gymflow.modules.member.domain.DuplicateHandling;
import in.gymflow.modules.member.domain.ImportStatus;
import in.gymflow.modules.member.domain.MemberImportFailure;
import in.gymflow.modules.member.domain.MemberImportSession;
import in.gymflow.modules.member.infra.MemberImportFailureRepository;
import in.gymflow.modules.member.infra.MemberImportSessionRepository;
import in.gymflow.security.CurrentUserAccountResolver;
import in.gymflow.tenancy.TenantContextFilter;

@SpringBootTest(classes = ApiApplication.class)
@ActiveProfiles("test")
@Import(MemberImportControllerIntegrationTests.NoOpTransactionManagerConfiguration.class)
class MemberImportControllerIntegrationTests {

	private static final String ORGANIZATION_HEADER = "X-Organization-Id";

	private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

	private static final UUID ORGANIZATION_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

	private static final UUID IMPORT_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

	private static final UUID USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

	private static final Instant CREATED_AT = Instant.parse("2026-04-12T10:15:30Z");

	private static final Instant COMPLETED_AT = Instant.parse("2026-04-12T10:20:30Z");

	private MockMvc mockMvc;

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private TenantContextFilter tenantContextFilter;

	@MockitoBean(name = "memberAuthorization")
	private MemberAuthorization memberAuthorization;

	@MockitoBean
	private MemberImportSessionRepository memberImportSessionRepository;

	@MockitoBean
	private MemberImportFailureRepository memberImportFailureRepository;

	@MockitoBean
	private CurrentUserAccountResolver currentUserAccountResolver;

	@MockitoBean
	private ProcessMemberImportService processMemberImportService;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
				.addFilters(this.tenantContextFilter)
				.build();
		when(this.memberAuthorization.canImportMembers()).thenReturn(true);
		when(this.currentUserAccountResolver.currentUserAccountId()).thenReturn(Optional.of(USER_ID));
	}

	@Test
	void postImportAcceptsMultipartRequestAndSchedulesAsyncProcessing() throws Exception {
		when(this.memberImportSessionRepository.findByOrganizationIdAndIdempotencyKey(ORGANIZATION_ID, IMPORT_ID))
				.thenReturn(Optional.empty());
		when(this.memberImportSessionRepository.saveAndFlush(any(MemberImportSession.class)))
				.thenAnswer(invocation -> {
					MemberImportSession session = invocation.getArgument(0);
					session.setId(IMPORT_ID);
					session.setCreatedAt(CREATED_AT);
					return session;
				});

		MockMultipartFile file = new MockMultipartFile(
				"file",
				"members.csv",
				"text/csv",
				"full_name,phone_number\nRahul Sharma,+919876543210\n".getBytes(StandardCharsets.UTF_8));
		MockMultipartFile options = new MockMultipartFile(
				"options",
				"",
				MediaType.APPLICATION_JSON_VALUE,
				"{\"duplicateHandling\":\"SKIP\",\"validateOnly\":true}".getBytes(StandardCharsets.UTF_8));

		this.mockMvc.perform(multipart("/api/v1/members/import")
						.file(file)
						.file(options)
						.with(csrf())
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID)
						.header(IDEMPOTENCY_HEADER, IMPORT_ID))
				.andExpect(status().isAccepted())
				.andExpect(header().string("Location", endsWith("/api/v1/members/import/" + IMPORT_ID)))
				.andExpect(jsonPath("$.importId").value(IMPORT_ID.toString()))
				.andExpect(jsonPath("$.status").value("VALIDATING"))
				.andExpect(jsonPath("$.fileName").value("members.csv"))
				.andExpect(jsonPath("$.totalRows").value(1))
				.andExpect(jsonPath("$.options.duplicateHandling").value("SKIP"))
				.andExpect(jsonPath("$.options.validateOnly").value(true))
				.andExpect(jsonPath("$.progress.processedRows").value(0))
				.andExpect(jsonPath("$.progress.succeededRows").value(0))
				.andExpect(jsonPath("$.progress.failedRows").value(0))
				.andExpect(jsonPath("$.progress.skippedRows").value(0));

		verify(this.memberImportSessionRepository).findByOrganizationIdAndIdempotencyKey(ORGANIZATION_ID, IMPORT_ID);
		verify(this.memberImportSessionRepository).saveAndFlush(any(MemberImportSession.class));
		verify(this.processMemberImportService).processImportAsync(
				eq(IMPORT_ID),
				any(byte[].class),
				eq(ORGANIZATION_ID),
				eq(USER_ID));
	}

	@Test
	void postImportRejectsMissingIdempotencyHeader() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
				"file",
				"members.csv",
				"text/csv",
				"full_name,phone_number\nRahul Sharma,+919876543210\n".getBytes(StandardCharsets.UTF_8));

		this.mockMvc.perform(multipart("/api/v1/members/import")
						.file(file)
						.with(csrf())
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID))
				.andExpect(status().isBadRequest());

		verify(this.memberImportSessionRepository, never()).saveAndFlush(any(MemberImportSession.class));
		verify(this.processMemberImportService, never()).processImportAsync(any(UUID.class), any(byte[].class), any(UUID.class),
				any(UUID.class));
	}

	@Test
	void postImportRejectsEmptyCsvFile() throws Exception {
		MockMultipartFile file = new MockMultipartFile("file", "members.csv", "text/csv", new byte[0]);

		this.mockMvc.perform(multipart("/api/v1/members/import")
						.file(file)
						.with(csrf())
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID)
						.header(IDEMPOTENCY_HEADER, IMPORT_ID))
				.andExpect(status().isBadRequest());

		verify(this.memberImportSessionRepository, never()).saveAndFlush(any(MemberImportSession.class));
	}

	@Test
	void postImportRejectsInvalidOrganizationHeaderBeforeReachingService() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
				"file",
				"members.csv",
				"text/csv",
				"full_name,phone_number\nRahul Sharma,+919876543210\n".getBytes(StandardCharsets.UTF_8));

		this.mockMvc.perform(multipart("/api/v1/members/import")
						.file(file)
						.with(csrf())
						.header(ORGANIZATION_HEADER, "not-a-uuid")
						.header(IDEMPOTENCY_HEADER, IMPORT_ID))
				.andExpect(status().isBadRequest());

		verify(this.memberImportSessionRepository, never()).findByOrganizationIdAndIdempotencyKey(any(UUID.class), any(UUID.class));
	}

	@Test
	void getImportStatusRequiresOrganizationHeader() throws Exception {
		this.mockMvc.perform(get("/api/v1/members/import/{importId}", IMPORT_ID))
				.andExpect(status().isBadRequest());

		verify(this.memberImportSessionRepository, never()).findByIdAndOrganizationId(any(UUID.class), any(UUID.class));
	}

	@Test
	void getImportStatusReturnsSessionDetailsAndRecentFailures() throws Exception {
		MemberImportSession session = createSession(ImportStatus.COMPLETED_WITH_FAILURES);
		MemberImportFailure failure = createFailure(
				1,
				"email",
				"DUPLICATE_IN_SYSTEM",
				"Email already registered",
				Map.of("full_name", "Rahul Sharma", "email", "rahul@example.com", "phone_number", "+919876543210"));

		when(this.memberImportSessionRepository.findByIdAndOrganizationId(IMPORT_ID, ORGANIZATION_ID))
				.thenReturn(Optional.of(session));
		when(this.memberImportFailureRepository.findByImportSessionIdOrderByRowNumberAscIdAsc(eq(IMPORT_ID), any(Pageable.class)))
				.thenReturn(List.of(failure));
		when(this.memberImportFailureRepository.countByImportSessionId(IMPORT_ID)).thenReturn(12L);

		this.mockMvc.perform(get("/api/v1/members/import/{importId}", IMPORT_ID)
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.importId").value(IMPORT_ID.toString()))
				.andExpect(jsonPath("$.status").value("COMPLETED_WITH_FAILURES"))
				.andExpect(jsonPath("$.progress.processedRows").value(5))
				.andExpect(jsonPath("$.progress.succeededRows").value(3))
				.andExpect(jsonPath("$.progress.failedRows").value(1))
				.andExpect(jsonPath("$.progress.skippedRows").value(1))
				.andExpect(jsonPath("$.recentFailures", hasSize(1)))
				.andExpect(jsonPath("$.recentFailures[0].row").value(1))
				.andExpect(jsonPath("$.recentFailures[0].field").value("email"))
				.andExpect(jsonPath("$.recentFailures[0].errorCode").value("DUPLICATE_IN_SYSTEM"))
				.andExpect(jsonPath("$.failuresTruncated").value(true))
				.andExpect(jsonPath("$.links.failures").value("/api/v1/members/import/" + IMPORT_ID + "/failures"));

		verify(this.memberImportSessionRepository).findByIdAndOrganizationId(IMPORT_ID, ORGANIZATION_ID);
		verify(this.memberImportFailureRepository).findByImportSessionIdOrderByRowNumberAscIdAsc(eq(IMPORT_ID), any(Pageable.class));
	}

	@Test
	void listImportHistoryRejectsInvalidStatusFilter() throws Exception {
		this.mockMvc.perform(get("/api/v1/members/import")
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID)
						.param("status", "broken"))
				.andExpect(status().isBadRequest());

		verify(this.memberImportSessionRepository, never()).findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(
				any(UUID.class), any(ImportStatus.class), any(Pageable.class));
	}

	@Test
	void listImportHistoryReturnsPageUsingExistingTenantScope() throws Exception {
		MemberImportSession first = createSession(ImportStatus.PROCESSING);
		MemberImportSession second = createSession(ImportStatus.VALIDATED);
		second.setId(UUID.fromString("44444444-4444-4444-4444-444444444444"));
		second.setFileName("members-2.csv");
		second.setCreatedAt(CREATED_AT.minusSeconds(60));
		MemberImportSession third = createSession(ImportStatus.COMPLETED);
		third.setId(UUID.fromString("55555555-5555-5555-5555-555555555555"));
		third.setFileName("members-3.csv");
		third.setCreatedAt(CREATED_AT.minusSeconds(120));

		when(this.memberImportSessionRepository.findByOrganizationIdOrderByCreatedAtDescIdDesc(eq(ORGANIZATION_ID), any(Pageable.class)))
				.thenReturn(List.of(first, second, third));

		this.mockMvc.perform(get("/api/v1/members/import")
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID)
						.param("limit", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imports", hasSize(2)))
				.andExpect(jsonPath("$.imports[0].importId").value(IMPORT_ID.toString()))
				.andExpect(jsonPath("$.imports[1].importId").value("44444444-4444-4444-4444-444444444444"))
				.andExpect(jsonPath("$.pageInfo.hasNextPage").value(true))
				.andExpect(jsonPath("$.pageInfo.endCursor").isNotEmpty());

		verify(this.memberImportSessionRepository).findByOrganizationIdOrderByCreatedAtDescIdDesc(eq(ORGANIZATION_ID), any(Pageable.class));
	}

	@Test
	void getImportFailuresReturnsMaskedFailureRows() throws Exception {
		MemberImportSession session = createSession(ImportStatus.COMPLETED_WITH_FAILURES);
		MemberImportFailure emailFailure = createFailure(
				4,
				"email",
				"DUPLICATE_IN_SYSTEM",
				"Email already registered",
				Map.of("full_name", "Rahul Sharma", "email", "rahul@example.com", "phone_number", "+919876543210"));
		MemberImportFailure phoneFailure = createFailure(
				4,
				"phone_number",
				"DUPLICATE_IN_SYSTEM",
				"Phone number already registered",
				Map.of("full_name", "Rahul Sharma", "email", "rahul@example.com", "phone_number", "+919876543210"));

		when(this.memberImportSessionRepository.findByIdAndOrganizationId(IMPORT_ID, ORGANIZATION_ID))
				.thenReturn(Optional.of(session));
		when(this.memberImportFailureRepository.findByImportSessionIdOrderByRowNumberAscIdAsc(IMPORT_ID))
				.thenReturn(List.of(emailFailure, phoneFailure));

		this.mockMvc.perform(get("/api/v1/members/import/{importId}/failures", IMPORT_ID)
						.header(ORGANIZATION_HEADER, ORGANIZATION_ID))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.importId").value(IMPORT_ID.toString()))
				.andExpect(jsonPath("$.failures", hasSize(1)))
				.andExpect(jsonPath("$.failures[0].row").value(4))
				.andExpect(jsonPath("$.failures[0].maskedData.full_name").value("Rahul Sharma"))
				.andExpect(jsonPath("$.failures[0].maskedData.email").value("r***@example.com"))
				.andExpect(jsonPath("$.failures[0].maskedData.phone_number").value("+91******3210"))
				.andExpect(jsonPath("$.failures[0].errors", hasSize(2)))
				.andExpect(jsonPath("$.pageInfo.hasNextPage").value(false));

		verify(this.memberImportSessionRepository).findByIdAndOrganizationId(IMPORT_ID, ORGANIZATION_ID);
		verify(this.memberImportFailureRepository).findByImportSessionIdOrderByRowNumberAscIdAsc(IMPORT_ID);
	}

	private static MemberImportSession createSession(ImportStatus status) {
		MemberImportSession session = new MemberImportSession();
		session.setId(IMPORT_ID);
		session.setOrganizationId(ORGANIZATION_ID);
		session.setIdempotencyKey(UUID.fromString("66666666-6666-6666-6666-666666666666"));
		session.setFileName("members.csv");
		session.setFileSizeBytes(128);
		session.setFileHash("sha256");
		session.setTotalRows(5);
		session.setProcessedRows(5);
		session.setSucceededRows(3);
		session.setFailedRows(1);
		session.setSkippedRows(1);
		session.setStatus(status);
		session.setDuplicateHandling(DuplicateHandling.SKIP);
		session.setValidateOnly(false);
		session.setInitiatedBy(USER_ID);
		session.setCreatedAt(CREATED_AT);
		session.setCompletedAt(COMPLETED_AT);
		return session;
	}

	private static MemberImportFailure createFailure(
			int rowNumber,
			String fieldName,
			String errorCode,
			String errorDetail,
			Map<String, String> rawData) {
		MemberImportFailure failure = new MemberImportFailure();
		failure.setId(UUID.randomUUID());
		failure.setImportSessionId(IMPORT_ID);
		failure.setRowNumber(rowNumber);
		failure.setRawData(rawData);
		failure.setFieldName(fieldName);
		failure.setErrorCode(errorCode);
		failure.setErrorDetail(errorDetail);
		failure.setCreatedAt(CREATED_AT);
		return failure;
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class NoOpTransactionManagerConfiguration {

		@Bean
		PlatformTransactionManager transactionManager() {
			return new AbstractPlatformTransactionManager() {

				@Override
				protected Object doGetTransaction() {
					return new Object();
				}

				@Override
				protected void doBegin(Object transaction, TransactionDefinition definition) {
				}

				@Override
				protected void doCommit(DefaultTransactionStatus status) {
				}

				@Override
				protected void doRollback(DefaultTransactionStatus status) {
				}
			};
		}

	}

}
