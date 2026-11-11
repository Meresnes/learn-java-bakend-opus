package course.ch01.exceptions;

import java.util.ArrayList;
import java.util.List;

public class ResourceReader {

    public static List<String> readAllLines(TrackedResource resource) {
        // try-with-resources закроет ресурс и при нормальном выходе, и при исключении.
        // (Java 9+: можно указать уже существующую effectively-final переменную.)
        try (resource) {
            List<String> result = new ArrayList<>();
            String line;
            while ((line = resource.readLine()) != null) {
                result.add(line);
            }
            return result;
        }
    }
}
