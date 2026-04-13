package in.gymflow.modules.member.application;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import in.gymflow.modules.member.domain.MemberStatus;

public record MemberSearchCriteria(
		String query,
		String escapedQuery,
		String phoneQuery,
		List<MemberStatus> statuses,
		Instant createdFrom,
		Instant createdTo,
		List<UUID> tagIds,
		int limit,
		Cursor after) {

	private static final int DEFAULT_LIMIT = 20;

	private static final int MAX_LIMIT = 100;

	public static MemberSearchCriteria create(
			String query,
			Collection<MemberStatus> statuses,
			Instant createdFrom,
			Instant createdTo,
			Collection<UUID> tagIds,
			Integer limit,
			String after) {
		if (createdFrom != null && createdTo != null && createdFrom.isAfter(createdTo)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "`createdFrom` cannot be after `createdTo`");
		}

		String normalizedQuery = StringUtils.hasText(query) ? query.trim() : null;

		return new MemberSearchCriteria(
				normalizedQuery,
				StringUtils.hasText(normalizedQuery) ? escapeLikePattern(normalizedQuery) : null,
				normalizePhoneSearchQuery(normalizedQuery),
				distinctStatuses(statuses),
				createdFrom,
				createdTo,
				distinctTagIds(tagIds),
				normalizeLimit(limit),
				decodeCursor(after));
	}

	public static String encodeCursor(Instant createdAt, UUID id) {
		return Base64.getUrlEncoder()
			.withoutPadding()
			.encodeToString((createdAt.toString() + "|" + id).getBytes(StandardCharsets.UTF_8));
	}

	private static int normalizeLimit(Integer limit) {
		if (limit == null) {
			return DEFAULT_LIMIT;
		}
		return Math.min(Math.max(limit, 1), MAX_LIMIT);
	}

	private static List<MemberStatus> distinctStatuses(Collection<MemberStatus> statuses) {
		if (statuses == null) {
			return List.of();
		}
		return statuses.stream()
			.filter(Objects::nonNull)
			.distinct()
			.toList();
	}

	private static List<UUID> distinctTagIds(Collection<UUID> tagIds) {
		if (tagIds == null) {
			return List.of();
		}
		return tagIds.stream()
			.filter(Objects::nonNull)
			.distinct()
			.toList();
	}

	private static Cursor decodeCursor(String after) {
		if (!StringUtils.hasText(after)) {
			return null;
		}

		try {
			String decoded = new String(Base64.getUrlDecoder().decode(after), StandardCharsets.UTF_8);
			String[] parts = decoded.split("\\|", 2);
			if (parts.length != 2) {
				throw new IllegalArgumentException("Cursor payload is invalid");
			}
			return new Cursor(Instant.parse(parts[0]), UUID.fromString(parts[1]));
		}
		catch (IllegalArgumentException | DateTimeParseException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid `after` cursor", exception);
		}
	}

	private static String normalizePhoneSearchQuery(String query) {
		if (!StringUtils.hasText(query)) {
			return null;
		}
		String digitsOnly = query.replaceAll("\\D", "");
		if (!StringUtils.hasText(digitsOnly)) {
			return null;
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
		return query.startsWith("+") ? "+" + digitsOnly : digitsOnly;
	}

	private static String escapeLikePattern(String query) {
		return query
			.replace("\\", "\\\\")
			.replace("%", "\\%")
			.replace("_", "\\_");
	}

	public record Cursor(
			Instant createdAt,
			UUID id) {
	}

}
