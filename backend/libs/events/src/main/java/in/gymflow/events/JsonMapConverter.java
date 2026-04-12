package in.gymflow.events;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Converter
public class JsonMapConverter implements AttributeConverter<Map<String, Object>, String> {

	private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
	};

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	@Override
	public String convertToDatabaseColumn(Map<String, Object> attribute) {
		try {
			return OBJECT_MAPPER.writeValueAsString(attribute == null ? Map.of() : attribute);
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Failed to serialize outbox payload", exception);
		}
	}

	@Override
	public Map<String, Object> convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isBlank()) {
			return new HashMap<>();
		}

		try {
			return OBJECT_MAPPER.readValue(dbData, MAP_TYPE);
		}
		catch (JacksonException exception) {
			throw new IllegalStateException("Failed to deserialize outbox payload", exception);
		}
	}

}
