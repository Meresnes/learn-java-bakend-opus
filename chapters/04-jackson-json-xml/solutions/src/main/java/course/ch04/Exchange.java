package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** ЭТАЛОН к уроку 5, шаги 1, 2 и 5. */
public class Exchange {

    // ШАГ 1
    public static String readVersion(String json) {
        try {
            JsonNode version = Mappers.json().readTree(json).path("meta").path("version");
            return version.isMissingNode() || version.isNull() ? "unknown" : version.asText();
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot read JSON", e);
        }
    }

    // ШАГ 2
    public static String jsonToXml(String json) {
        try {
            Country country = Mappers.json().readValue(json, Country.class);
            return Mappers.xml().writeValueAsString(country);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot convert JSON to XML", e);
        }
    }

    // ШАГ 5
    public static ImportResult importDictionary(String xml) {
        Dictionary dictionary;
        try {
            dictionary = Mappers.xml().readValue(xml, Dictionary.class);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot read dictionary", e);
        }
        List<Country> accepted = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<String> seenCodes = new HashSet<>();
        for (Country country : dictionary.getItems()) {
            String code = country.getCode();
            if (code == null || !code.matches("[A-Z]{2}")) {
                errors.add("Invalid code: " + code);
            } else if (country.getName() == null || country.getName().isBlank()) {
                errors.add("Empty name for code: " + code);
            } else if (!seenCodes.add(code)) {
                errors.add("Duplicate code: " + code);
            } else {
                accepted.add(country);
            }
        }
        return new ImportResult(accepted, errors);
    }
}
