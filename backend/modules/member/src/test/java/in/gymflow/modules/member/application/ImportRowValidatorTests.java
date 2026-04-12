package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import in.gymflow.modules.member.domain.ImportErrorCode;

import static org.assertj.core.api.Assertions.assertThat;

class ImportRowValidatorTests {

	@Test
	void validRowReturnsNoErrors() {
		Map<String, String> row = createRow("Rahul Sharma", "+919876543210", "rahul@example.com", "", "ACTIVE");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).isEmpty();
	}

	@Test
	void validRowWithOnlyRequiredFields() {
		Map<String, String> row = createRow("Rahul Sharma", "+919876543210", "", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).isEmpty();
	}

	@Test
	void missingFullNameReportsError() {
		Map<String, String> row = createRow("", "+919876543210", "", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().fieldName()).isEqualTo("full_name");
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.MISSING_REQUIRED_FIELD);
	}

	@Test
	void missingPhoneNumberReportsError() {
		Map<String, String> row = createRow("Rahul", "", "", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().fieldName()).isEqualTo("phone_number");
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.MISSING_REQUIRED_FIELD);
	}

	@Test
	void missingBothRequiredFieldsReportsBothErrors() {
		Map<String, String> row = createRow("", "", "", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(2);
		assertThat(errors).extracting(ImportRowError::fieldName).containsExactly("full_name", "phone_number");
	}

	@Test
	void invalidEmailFormatReportsError() {
		Map<String, String> row = createRow("Rahul", "+919876543210", "not-an-email", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.INVALID_EMAIL);
	}

	@Test
	void emailTooLongReportsError() {
		String longEmail = "a".repeat(310) + "@example.com";
		Map<String, String> row = createRow("Rahul", "+919876543210", longEmail, "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.INVALID_EMAIL);
	}

	@Test
	void fullNameTooLongReportsError() {
		String longName = "A".repeat(256);
		Map<String, String> row = createRow(longName, "+919876543210", "", "", "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.INVALID_FORMAT);
	}

	@Test
	void memberCodeTooLongReportsError() {
		String longCode = "MBR-" + "A".repeat(20);
		Map<String, String> row = createRow("Rahul", "+919876543210", "", longCode, "");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.INVALID_FORMAT);
	}

	@Test
	void invalidStatusReportsError() {
		Map<String, String> row = createRow("Rahul", "+919876543210", "", "", "INVALID");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSize(1);
		assertThat(errors.getFirst().errorCode()).isEqualTo(ImportErrorCode.INVALID_STATUS);
	}

	@Test
	void statusIsCaseInsensitive() {
		Map<String, String> row = createRow("Rahul", "+919876543210", "", "", "active");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).isEmpty();
	}

	@Test
	void validEmailFormats() {
		for (String email : List.of("test@example.com", "user.name@domain.co.in", "user+tag@sub.example.com")) {
			Map<String, String> row = createRow("Rahul", "+919876543210", email, "", "");
			List<ImportRowError> errors = ImportRowValidator.validate(row);
			assertThat(errors).as("Email should be valid: " + email).isEmpty();
		}
	}

	@Test
	void allValidStatuses() {
		for (String status : List.of("ACTIVE", "PAUSED", "EXPIRED", "SUSPENDED", "CANCELLED")) {
			Map<String, String> row = createRow("Rahul", "+919876543210", "", "", status);
			List<ImportRowError> errors = ImportRowValidator.validate(row);
			assertThat(errors).as("Status should be valid: " + status).isEmpty();
		}
	}

	@Test
	void multipleErrorsInOneRow() {
		Map<String, String> row = createRow("", "", "not-email", "A".repeat(25), "INVALID");
		List<ImportRowError> errors = ImportRowValidator.validate(row);
		assertThat(errors).hasSizeGreaterThanOrEqualTo(4);
	}

	private Map<String, String> createRow(String fullName, String phoneNumber, String email, String memberCode,
			String status) {
		Map<String, String> row = new LinkedHashMap<>();
		row.put("full_name", fullName);
		row.put("phone_number", phoneNumber);
		row.put("email", email);
		row.put("member_code", memberCode);
		row.put("status", status);
		return row;
	}

}
