package in.gymflow.modules.member.application;

class CsvParseException extends RuntimeException {

	CsvParseException(String message) {
		super(message);
	}

	CsvParseException(String message, Throwable cause) {
		super(message, cause);
	}

}
