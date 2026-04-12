package in.gymflow.modules.member.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import in.gymflow.modules.member.domain.ImportErrorCode;
import in.gymflow.modules.member.domain.MemberStatus;

final class ImportRowValidator {

	private static final Pattern EMAIL_PATTERN = Pattern.compile(
			"^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$");

	private static final int MAX_FULL_NAME_LENGTH = 255;

	private static final int MAX_EMAIL_LENGTH = 320;

	private static final int MAX_MEMBER_CODE_LENGTH = 20;

	private ImportRowValidator() {
	}

	static List<ImportRowError> validate(Map<String, String> rowData) {
		List<ImportRowError> errors = new ArrayList<>();

		String fullName = rowData.getOrDefault("full_name", "").trim();
		if (fullName.isEmpty()) {
			errors.add(new ImportRowError("full_name", ImportErrorCode.MISSING_REQUIRED_FIELD, "Full name is required"));
		}
		else if (fullName.length() > MAX_FULL_NAME_LENGTH) {
			errors.add(new ImportRowError("full_name", ImportErrorCode.INVALID_FORMAT,
					"Full name must not exceed " + MAX_FULL_NAME_LENGTH + " characters"));
		}

		String phoneNumber = rowData.getOrDefault("phone_number", "").trim();
		if (phoneNumber.isEmpty()) {
			errors.add(
					new ImportRowError("phone_number", ImportErrorCode.MISSING_REQUIRED_FIELD, "Phone number is required"));
		}

		String email = rowData.getOrDefault("email", "").trim();
		if (!email.isEmpty()) {
			if (email.length() > MAX_EMAIL_LENGTH) {
				errors.add(new ImportRowError("email", ImportErrorCode.INVALID_EMAIL,
						"Email must not exceed " + MAX_EMAIL_LENGTH + " characters"));
			}
			else if (!EMAIL_PATTERN.matcher(email).matches()) {
				errors.add(new ImportRowError("email", ImportErrorCode.INVALID_EMAIL, "Invalid email format"));
			}
		}

		String memberCode = rowData.getOrDefault("member_code", "").trim();
		if (!memberCode.isEmpty() && memberCode.length() > MAX_MEMBER_CODE_LENGTH) {
			errors.add(new ImportRowError("member_code", ImportErrorCode.INVALID_FORMAT,
					"Member code must not exceed " + MAX_MEMBER_CODE_LENGTH + " characters"));
		}

		String status = rowData.getOrDefault("status", "").trim();
		if (!status.isEmpty()) {
			try {
				MemberStatus.valueOf(status.toUpperCase(Locale.ROOT));
			}
			catch (IllegalArgumentException exception) {
				errors.add(new ImportRowError("status", ImportErrorCode.INVALID_STATUS,
						"Invalid status: " + status + ". Allowed: ACTIVE, PAUSED, EXPIRED, SUSPENDED, CANCELLED"));
			}
		}

		return errors;
	}

}
