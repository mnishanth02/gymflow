package in.gymflow.modules.member.application;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

final class MemberInputNormalizer {

	private MemberInputNormalizer() {
	}

	static String normalizeFullName(String fullName) {
		if (!StringUtils.hasText(fullName)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name is required");
		}
		return fullName.trim().replaceAll("\\s+", " ");
	}

	static String normalizeEmail(String email) {
		if (!StringUtils.hasText(email)) {
			return null;
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}

	static String normalizePhoneNumber(String phoneNumber) {
		if (!StringUtils.hasText(phoneNumber)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}

		String trimmedPhoneNumber = phoneNumber.trim();
		String digitsOnly = trimmedPhoneNumber.replaceAll("\\D", "");
		if (!StringUtils.hasText(digitsOnly)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}

		if (digitsOnly.length() == 10) {
			return "+91" + digitsOnly;
		}
		if (digitsOnly.length() == 11 && digitsOnly.startsWith("0")) {
			return "+91" + digitsOnly.substring(1);
		}
		if (digitsOnly.length() == 12 && digitsOnly.startsWith("91")) {
			return "+" + digitsOnly;
		}
		if (digitsOnly.length() == 13 && digitsOnly.startsWith("091")) {
			return "+91" + digitsOnly.substring(3);
		}
		if (digitsOnly.length() < 7) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is invalid");
		}
		return trimmedPhoneNumber.startsWith("+") ? "+" + digitsOnly : digitsOnly;
	}

	static String comparablePhoneNumber(String phoneNumber) {
		if (!StringUtils.hasText(phoneNumber)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}

		String digitsOnly = phoneNumber.replaceAll("\\D", "");
		if (!StringUtils.hasText(digitsOnly)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
		}
		if (digitsOnly.length() == 13 && digitsOnly.startsWith("091")) {
			return digitsOnly.substring(3);
		}
		if (digitsOnly.length() == 12 && digitsOnly.startsWith("91")) {
			return digitsOnly.substring(2);
		}
		if (digitsOnly.length() == 11 && digitsOnly.startsWith("0")) {
			return digitsOnly.substring(1);
		}
		if (digitsOnly.length() < 7) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is invalid");
		}
		return phoneNumber.trim().startsWith("+") ? "+" + digitsOnly : digitsOnly;
	}

	static String normalizeTagName(String tagName) {
		if (!StringUtils.hasText(tagName)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag name is required");
		}
		return tagName.trim().replaceAll("\\s+", " ");
	}

	static String normalizePresetName(String presetName) {
		if (!StringUtils.hasText(presetName)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preset name is required");
		}
		return presetName.trim().replaceAll("\\s+", " ");
	}

}
