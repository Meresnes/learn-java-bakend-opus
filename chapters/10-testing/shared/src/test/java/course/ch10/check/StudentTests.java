package course.ch10.check;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Готовый код. Читает отчёты о запуске твоих тестов (задачи studentTests и mutant_* в build.gradle.kts)
 * и решает, выполнен ли шаг. Этот файл менять не нужно.
 */
final class StudentTests {

    private static final Path ROOT = Path.of(System.getProperty("ch10.reports", "build/ch10-reports"));

    private record Outcome(String className, String name, String failure) {
    }

    /**
     * Шаг выполнен, если тесты класса {@code testClass} есть, все проходят на правильном коде
     * и каждый мутант (класс с намеренной ошибкой) роняет хотя бы один из них.
     *
     * @param mutants id мутанта (папка в mutants/) → описание ошибки, которую тесты должны заметить
     */
    static void check(String testClass, Map<String, String> mutants) {
        List<Outcome> original = outcomes(ROOT.resolve("original"), testClass);
        String simpleName = testClass.substring(testClass.lastIndexOf('.') + 1);
        if (original.isEmpty()) {
            throw new AssertionError("В классе " + simpleName + " не запустилось ни одного теста. "
                    + "Проверь, что методы помечены @Test (или @ParameterizedTest) и класс компилируется.");
        }
        List<String> failed = original.stream()
                .filter(o -> o.failure() != null)
                .map(o -> "  - " + o.name() + ": " + o.failure())
                .toList();
        if (!failed.isEmpty()) {
            throw new AssertionError("Тесты " + simpleName + " должны проходить на правильном коде, а эти упали:\n"
                    + String.join("\n", failed));
        }
        List<String> missed = new ArrayList<>();
        mutants.forEach((id, description) -> {
            boolean caught = outcomes(ROOT.resolve("mutants").resolve(id), testClass).stream()
                    .anyMatch(o -> o.failure() != null);
            if (!caught) {
                missed.add("  - " + description);
            }
        });
        if (!missed.isEmpty()) {
            throw new AssertionError("Тесты " + simpleName + " проходят, но не замечают " + missed.size()
                    + " из " + mutants.size() + " ошибок в коде. Добавь проверки, которые упадут, если в коде:\n"
                    + String.join("\n", missed));
        }
    }

    static Map<String, String> mutants(String... idAndDescription) {
        Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i < idAndDescription.length; i += 2) {
            result.put(idAndDescription[i], idAndDescription[i + 1]);
        }
        return result;
    }

    private static List<Outcome> outcomes(Path dir, String testClass) {
        if (!Files.isDirectory(dir)) {
            throw new AssertionError("Нет отчёта " + dir + ". Запускай проверку через Gradle: ./gradlew :ch10-testing:test");
        }
        List<Outcome> result = new ArrayList<>();
        try (Stream<Path> files = Files.list(dir)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".xml")).toList()) {
                Document xml = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile());
                NodeList cases = xml.getElementsByTagName("testcase");
                for (int i = 0; i < cases.getLength(); i++) {
                    Element testCase = (Element) cases.item(i);
                    String className = testCase.getAttribute("classname");
                    if (className.equals(testClass) || className.startsWith(testClass + "$")) {
                        result.add(new Outcome(className, testCase.getAttribute("name"), failure(testCase)));
                    }
                }
            }
        } catch (IOException | javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException e) {
            throw new AssertionError("Не удалось прочитать отчёт " + dir + ": " + e.getMessage(), e);
        }
        return result;
    }

    private static String failure(Element testCase) {
        for (String tag : List.of("failure", "error")) {
            NodeList nodes = testCase.getElementsByTagName(tag);
            if (nodes.getLength() > 0) {
                Element problem = (Element) nodes.item(0);
                String message = problem.getAttribute("message");
                if (message.isBlank()) {
                    message = problem.getAttribute("type");
                }
                return message.lines().findFirst().orElse(message);
            }
        }
        return null;
    }

    private StudentTests() {
    }
}
