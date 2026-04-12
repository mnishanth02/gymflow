package in.gymflow.modules.member.application;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

final class CsvFileParser {

	private static final byte[] UTF8_BOM = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };

	private static final Set<Character> FORMULA_PREFIXES = Set.of('=', '@');

	private static final Set<String> SANITIZE_EXEMPT_HEADERS = Set.of("phone_number", "full_name", "member_code");

	static final Set<String> REQUIRED_HEADERS = Set.of("full_name", "phone_number");

	static final Set<String> KNOWN_HEADERS = Set.of("full_name", "email", "phone_number", "member_code", "status");

	private CsvFileParser() {
	}

	static ParsedCsv parse(byte[] csvBytes) {
		byte[] cleanedBytes = stripBom(csvBytes);
		try (Reader reader = new InputStreamReader(new ByteArrayInputStream(cleanedBytes), StandardCharsets.UTF_8);
				CSVReader csvReader = new CSVReader(reader)) {

			String[] headerRow = csvReader.readNext();
			if (headerRow == null || headerRow.length == 0) {
				throw new CsvParseException("CSV file is empty or has no header row");
			}

			List<String> headers = Arrays.stream(headerRow)
				.map(header -> header.trim().toLowerCase(Locale.ROOT))
				.toList();

			for (String required : REQUIRED_HEADERS) {
				if (!headers.contains(required)) {
					throw new CsvParseException("Missing required header: " + required);
				}
			}

			List<ParsedRow> rows = new ArrayList<>();
			String[] line;
			int rowNumber = 1;
			while ((line = csvReader.readNext()) != null) {
				if (isEmptyRow(line)) {
					rowNumber++;
					continue;
				}

				Map<String, String> rowData = new LinkedHashMap<>();
				for (int index = 0; index < headers.size(); index++) {
					String header = headers.get(index);
					String rawValue = index < line.length ? line[index].trim() : "";
					String value = SANITIZE_EXEMPT_HEADERS.contains(header) ? rawValue : sanitizeValue(rawValue);
					rowData.put(header, value);
				}
				rows.add(new ParsedRow(rowNumber, rowData));
				rowNumber++;
			}

			return new ParsedCsv(headers, rows);
		}
		catch (CsvException exception) {
			throw new CsvParseException("Failed to parse CSV: " + exception.getMessage(), exception);
		}
		catch (java.io.IOException exception) {
			throw new CsvParseException("Failed to read CSV: " + exception.getMessage(), exception);
		}
	}

	private static byte[] stripBom(byte[] bytes) {
		if (bytes.length >= 3
				&& bytes[0] == UTF8_BOM[0]
				&& bytes[1] == UTF8_BOM[1]
				&& bytes[2] == UTF8_BOM[2]) {
			return Arrays.copyOfRange(bytes, 3, bytes.length);
		}
		return bytes;
	}

	private static boolean isEmptyRow(String[] row) {
		for (String cell : row) {
			if (cell != null && !cell.trim().isEmpty()) {
				return false;
			}
		}
		return true;
	}

	private static String sanitizeValue(String value) {
		if (value.isEmpty()) {
			return value;
		}
		if (FORMULA_PREFIXES.contains(value.charAt(0))) {
			return "'" + value;
		}
		return value;
	}

	record ParsedCsv(List<String> headers, List<ParsedRow> rows) {
	}

	record ParsedRow(int rowNumber, Map<String, String> data) {
	}

}
