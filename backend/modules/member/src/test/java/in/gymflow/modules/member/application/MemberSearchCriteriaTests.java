package in.gymflow.modules.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.MemberStatus;

class MemberSearchCriteriaTests {

	@Test
	void decodesOpaqueCursorAndNormalizesPhoneQuery() {
		String cursor = MemberSearchCriteria.encodeCursor(
				Instant.parse("2026-04-12T09:30:00Z"),
				UUID.fromString("56e57bb3-cccb-4c2f-9316-0acef7ed9ba0"));

		MemberSearchCriteria criteria = MemberSearchCriteria.create(
				"+91 (98765) 43210",
				List.of(MemberStatus.ACTIVE),
				null,
				null,
				List.of(UUID.randomUUID()),
				150,
				cursor);

		assertThat(criteria.query()).isEqualTo("+91 (98765) 43210");
		assertThat(criteria.phoneQuery()).isEqualTo("9876543210");
		assertThat(criteria.limit()).isEqualTo(100);
		assertThat(criteria.after()).isNotNull();
		assertThat(criteria.after().createdAt()).isEqualTo(Instant.parse("2026-04-12T09:30:00Z"));
	}

	@Test
	void normalizesLocalPhoneSearchFormats() {
		MemberSearchCriteria zeroPrefixed = MemberSearchCriteria.create(
				"09876543210",
				List.of(),
				null,
				null,
				List.of(),
				20,
				null);
		MemberSearchCriteria zeroNineOnePrefixed = MemberSearchCriteria.create(
				"0919876543210",
				List.of(),
				null,
				null,
				List.of(),
				20,
				null);
		MemberSearchCriteria countryPrefixed = MemberSearchCriteria.create(
				"919876543210",
				List.of(),
				null,
				null,
				List.of(),
				20,
				null);

		assertThat(zeroPrefixed.phoneQuery()).isEqualTo("9876543210");
		assertThat(zeroNineOnePrefixed.phoneQuery()).isEqualTo("9876543210");
		assertThat(countryPrefixed.phoneQuery()).isEqualTo("9876543210");
	}

	@Test
	void rejectsInvalidDateRanges() {
		assertThatThrownBy(() -> MemberSearchCriteria.create(
				null,
				List.of(),
				Instant.parse("2026-04-13T00:00:00Z"),
				Instant.parse("2026-04-12T00:00:00Z"),
				List.of(),
				20,
				null))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getReason())
				.isEqualTo("`createdFrom` cannot be after `createdTo`"));
	}

	@Test
	void rejectsInvalidCursorPayload() {
		assertThatThrownBy(() -> MemberSearchCriteria.create(null, List.of(), null, null, List.of(), 20, "broken-cursor"))
			.isInstanceOf(ResponseStatusException.class)
			.satisfies(exception -> assertThat(((ResponseStatusException) exception).getReason())
				.isEqualTo("Invalid `after` cursor"));
	}

}
