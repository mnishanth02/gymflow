package in.gymflow.modules.member.application;

import java.util.Optional;

import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.ImportErrorCode;

final class ImportInputAdapter {

	private ImportInputAdapter() {
	}

	static NormalizationResult normalizeFullName(String fullName) {
		try {
			return NormalizationResult.success(MemberInputNormalizer.normalizeFullName(fullName));
		}
		catch (ResponseStatusException exception) {
			return NormalizationResult.error(
					new ImportRowError("full_name", ImportErrorCode.NORMALIZATION_ERROR, exception.getReason()));
		}
	}

	static NormalizationResult normalizeEmail(String email) {
		try {
			String normalized = MemberInputNormalizer.normalizeEmail(email);
			return NormalizationResult.success(normalized);
		}
		catch (ResponseStatusException exception) {
			return NormalizationResult.error(
					new ImportRowError("email", ImportErrorCode.NORMALIZATION_ERROR, exception.getReason()));
		}
	}

	static NormalizationResult normalizePhoneNumber(String phoneNumber) {
		try {
			return NormalizationResult.success(MemberInputNormalizer.normalizePhoneNumber(phoneNumber));
		}
		catch (ResponseStatusException exception) {
			return NormalizationResult.error(
					new ImportRowError("phone_number", ImportErrorCode.NORMALIZATION_ERROR, exception.getReason()));
		}
	}

	static NormalizationResult comparablePhoneNumber(String phoneNumber) {
		try {
			return NormalizationResult.success(MemberInputNormalizer.comparablePhoneNumber(phoneNumber));
		}
		catch (ResponseStatusException exception) {
			return NormalizationResult.error(
					new ImportRowError("phone_number", ImportErrorCode.NORMALIZATION_ERROR, exception.getReason()));
		}
	}

	record NormalizationResult(String value, ImportRowError error) {

		static NormalizationResult success(String value) {
			return new NormalizationResult(value, null);
		}

		static NormalizationResult error(ImportRowError error) {
			return new NormalizationResult(null, error);
		}

		boolean hasError() {
			return this.error != null;
		}

		Optional<String> optionalValue() {
			return Optional.ofNullable(this.value);
		}

	}

}
