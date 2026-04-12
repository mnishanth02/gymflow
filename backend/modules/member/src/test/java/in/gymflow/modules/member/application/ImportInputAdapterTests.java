package in.gymflow.modules.member.application;

import in.gymflow.modules.member.domain.ImportErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ImportInputAdapterTests {

	@Test
	void normalizesValidFullName() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizeFullName("  Rahul  Sharma  ");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("Rahul Sharma");
	}

	@Test
	void catchesFullNameValidationError() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizeFullName("");
		assertThat(result.hasError()).isTrue();
		assertThat(result.error().fieldName()).isEqualTo("full_name");
		assertThat(result.error().errorCode()).isEqualTo(ImportErrorCode.NORMALIZATION_ERROR);
	}

	@Test
	void catchesNullFullNameValidationError() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizeFullName(null);
		assertThat(result.hasError()).isTrue();
		assertThat(result.error().fieldName()).isEqualTo("full_name");
	}

	@Test
	void normalizesValidEmail() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizeEmail("Rahul@Example.COM");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("rahul@example.com");
	}

	@Test
	void normalizesBlankEmailToNull() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizeEmail("  ");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isNull();
	}

	@Test
	void normalizesValidPhoneNumber10Digits() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("9876543210");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("+919876543210");
	}

	@Test
	void normalizesPhoneWith91Prefix() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("919876543210");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("+919876543210");
	}

	@Test
	void normalizesPhoneWithPlus91Prefix() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("+919876543210");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("+919876543210");
	}

	@Test
	void normalizesPhoneWith0Prefix() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("09876543210");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("+919876543210");
	}

	@Test
	void catchesInvalidPhoneNumber() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("123");
		assertThat(result.hasError()).isTrue();
		assertThat(result.error().fieldName()).isEqualTo("phone_number");
		assertThat(result.error().errorCode()).isEqualTo(ImportErrorCode.NORMALIZATION_ERROR);
	}

	@Test
	void catchesEmptyPhoneNumber() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.normalizePhoneNumber("");
		assertThat(result.hasError()).isTrue();
		assertThat(result.error().fieldName()).isEqualTo("phone_number");
	}

	@Test
	void comparablePhoneNumberReturns10Digits() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.comparablePhoneNumber("+919876543210");
		assertThat(result.hasError()).isFalse();
		assertThat(result.value()).isEqualTo("9876543210");
	}

	@Test
	void comparablePhoneNumberCatchesError() {
		ImportInputAdapter.NormalizationResult result = ImportInputAdapter.comparablePhoneNumber("");
		assertThat(result.hasError()).isTrue();
		assertThat(result.error().fieldName()).isEqualTo("phone_number");
	}

}
