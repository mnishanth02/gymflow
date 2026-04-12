package in.gymflow.modules.member.application;

import java.util.LinkedHashMap;
import java.util.Map;

final class MemberAuditSupport {

	private MemberAuditSupport() {
	}

	static Map<String, Object> change(String before, String after) {
		Map<String, Object> detail = new LinkedHashMap<>();
		detail.put("before", before);
		detail.put("after", after);
		return java.util.Collections.unmodifiableMap(detail);
	}

	static Map<String, Object> immutableChanges(Map<String, Object> changes) {
		return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(changes));
	}

	static String maskFullName(String fullName) {
		if (fullName == null || fullName.isBlank()) {
			return null;
		}
		return java.util.Arrays.stream(fullName.trim().split("\\s+"))
			.filter(part -> !part.isBlank())
			.map(part -> part.substring(0, 1) + "***")
			.collect(java.util.stream.Collectors.joining(" "));
	}

	static String maskEmail(String email) {
		if (email == null || email.isBlank()) {
			return null;
		}
		int atIndex = email.indexOf('@');
		if (atIndex <= 0) {
			return "***";
		}
		return email.substring(0, 1) + "***" + email.substring(atIndex);
	}

	static String maskPhoneNumber(String phoneNumber) {
		if (phoneNumber == null || phoneNumber.isBlank()) {
			return null;
		}
		String digitsOnly = phoneNumber.replaceAll("\\D", "");
		if (digitsOnly.length() <= 4) {
			return "***";
		}
		String lastFour = digitsOnly.substring(digitsOnly.length() - 4);
		if (phoneNumber.startsWith("+") && digitsOnly.length() > 6) {
			return "+" + digitsOnly.substring(0, 2) + "******" + lastFour;
		}
		return "******" + lastFour;
	}

	static String photoState(String objectKey) {
		return objectKey == null || objectKey.isBlank() ? "none" : "present";
	}

	static String photoAction(String beforeObjectKey, String afterObjectKey) {
		if ((beforeObjectKey == null || beforeObjectKey.isBlank()) && (afterObjectKey == null || afterObjectKey.isBlank())) {
			return "none";
		}
		if (beforeObjectKey == null || beforeObjectKey.isBlank()) {
			return "added";
		}
		if (afterObjectKey == null || afterObjectKey.isBlank()) {
			return "removed";
		}
		return "replaced";
	}

}
