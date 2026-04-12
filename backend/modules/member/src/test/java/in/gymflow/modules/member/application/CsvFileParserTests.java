package in.gymflow.modules.member.application;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvFileParserTests {

	@Test
	void parsesValidCsvWithAllHeaders() {
		String csv = "full_name,email,phone_number,member_code,status\nRahul Sharma,rahul@example.com,+919876543210,,ACTIVE\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows()).hasSize(1);
		assertThat(result.rows().getFirst().rowNumber()).isEqualTo(1);
		Map<String, String> row = result.rows().getFirst().data();
		assertThat(row.get("full_name")).isEqualTo("Rahul Sharma");
		assertThat(row.get("email")).isEqualTo("rahul@example.com");
		assertThat(row.get("phone_number")).isEqualTo("+919876543210");
		assertThat(row.get("member_code")).isEmpty();
		assertThat(row.get("status")).isEqualTo("ACTIVE");
	}

	@Test
	void parsesMinimalCsvWithRequiredFieldsOnly() {
		String csv = "full_name,phone_number\nRahul Sharma,+919876543210\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows()).hasSize(1);
		assertThat(result.headers()).containsExactly("full_name", "phone_number");
	}

	@Test
	void handlesUtf8BOM() {
		byte[] bom = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };
		String csv = "full_name,phone_number\nRahul,+919876543210\n";
		byte[] csvWithBom = new byte[bom.length + csv.getBytes(StandardCharsets.UTF_8).length];
		System.arraycopy(bom, 0, csvWithBom, 0, bom.length);
		System.arraycopy(csv.getBytes(StandardCharsets.UTF_8), 0, csvWithBom, bom.length, csv.getBytes(StandardCharsets.UTF_8).length);

		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csvWithBom);
		assertThat(result.rows()).hasSize(1);
		assertThat(result.rows().getFirst().data().get("full_name")).isEqualTo("Rahul");
	}

	@Test
	void skipsEmptyRows() {
		String csv = "full_name,phone_number\nRahul,+919876543210\n\n\nPriya,+919876543211\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows()).hasSize(2);
		assertThat(result.rows().get(0).rowNumber()).isEqualTo(1);
		assertThat(result.rows().get(1).rowNumber()).isEqualTo(4);
	}

	@Test
	void trimsWhitespace() {
		String csv = "full_name , phone_number \n  Rahul Sharma  ,  +919876543210  \n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows().getFirst().data().get("full_name")).isEqualTo("Rahul Sharma");
		assertThat(result.rows().getFirst().data().get("phone_number")).isEqualTo("+919876543210");	}

	@Test
	void caseInsensitiveHeaders(){
		String csv = "FULL_NAME,Phone_Number\nRahul,+919876543210\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows().getFirst().data().get("full_name")).isEqualTo("Rahul");
	}

	@Test
	void rejectsMissingRequiredHeader() {
		String csv = "email,phone_number\ntest@example.com,+919876543210\n";
		assertThatThrownBy(() -> CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8)))
			.isInstanceOf(CsvParseException.class)
			.hasMessageContaining("Missing required header: full_name");
	}

	@Test
	void rejectsEmptyFile() {
		assertThatThrownBy(() -> CsvFileParser.parse(new byte[0]))
			.isInstanceOf(CsvParseException.class)
			.hasMessageContaining("empty");
	}

	@Test
	void handlesQuotedFieldsWithCommas() {
		String csv = "full_name,phone_number\n\"Sharma, Rahul\",+919876543210\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows().getFirst().data().get("full_name")).isEqualTo("Sharma, Rahul");
	}

	@Test
	void sanitizesFormulaInjection() {
		String csv = "full_name,phone_number,email\nRahul,+919876543210,=CMD()\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows().getFirst().data().get("email")).isEqualTo("'=CMD()");
	}

	@Test
	void sanitizesVariousFormulaPrefixes() {
		String csv = "full_name,phone_number,email,member_code\n+test,+919876543210,=evil,@test\n";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		Map<String, String> row = result.rows().getFirst().data();
		// full_name, phone_number, member_code are exempt from sanitization
		assertThat(row.get("full_name")).isEqualTo("+test");
		assertThat(row.get("phone_number")).isEqualTo("+919876543210");
		// email is sanitized for = and @ prefixes
		assertThat(row.get("email")).isEqualTo("'=evil");
		// member_code is exempt from sanitization
		assertThat(row.get("member_code")).isEqualTo("@test");
	}

	@Test
	void parsesMultipleValidRows() {
		String csv = """
				full_name,email,phone_number,member_code,status
				Rahul Sharma,rahul@example.com,+919876543210,,ACTIVE
				Priya Patel,,09876543211,MBR-CUSTOM01,ACTIVE
				Amit Kumar,amit@example.com,9876543212,,
				""";
		CsvFileParser.ParsedCsv result = CsvFileParser.parse(csv.getBytes(StandardCharsets.UTF_8));

		assertThat(result.rows()).hasSize(3);
		assertThat(result.rows().get(0).data().get("full_name")).isEqualTo("Rahul Sharma");
		assertThat(result.rows().get(1).data().get("member_code")).isEqualTo("MBR-CUSTOM01");
		assertThat(result.rows().get(2).data().get("email")).isEqualTo("amit@example.com");
	}

}
