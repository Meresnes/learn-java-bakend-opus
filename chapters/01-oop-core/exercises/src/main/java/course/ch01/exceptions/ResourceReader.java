package course.ch01.exceptions;

import java.util.ArrayList;
import java.util.List;

// ════════════════════════════════════════════════════════════════
// ШАГ 5. ResourceReader — ИСПРАВЬ БАГ: ресурс не закрывается при ошибке чтения.
// ════════════════════════════════════════════════════════════════
public class ResourceReader {

    public static List<String> readAllLines(TrackedResource resource) {
        List<String> result = new ArrayList<>();
        String line;
        while ((line = resource.readLine()) != null) {
            result.add(line);
        }
        resource.close();
        return result;
    }
}
