package course.ch00;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ЭТАЛОН к уроку 2. Сравни со своим кодом после того, как тесты стали зелёными.
 * Твоё решение может отличаться: главное, что тесты проходят.
 */
public class Warmup {

    // ШАГ 1
    public static String greet(String name) {
        if (name == null || name.isBlank()) {
            return "Hello, stranger!";
        }
        return "Hello, " + name.strip() + "!";
    }

    // ШАГ 2
    public static int sumEven(int[] numbers) {
        int sum = 0;
        for (int x : numbers) {
            if (x % 2 == 0) {
                sum += x;
            }
        }
        return sum;
    }

    // ШАГ 3
    public static double average(List<Integer> numbers) {
        if (numbers.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (int n : numbers) {
            sum += n;
        }
        // Баг был здесь: int / int отбрасывает дробную часть. Приводим sum к double.
        return (double) sum / numbers.size();
    }

    // ШАГ 4
    public static boolean sameLogin(String a, String b) {
        // Было: return a == b;  (сравнение ссылок, а не содержимого)
        if (a == null || b == null) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

    // ШАГ 5
    public static List<String> fizzBuzz(int n) {
        List<String> result = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (i % 15 == 0) {
                result.add("FizzBuzz");
            } else if (i % 3 == 0) {
                result.add("Fizz");
            } else if (i % 5 == 0) {
                result.add("Buzz");
            } else {
                result.add(String.valueOf(i));
            }
        }
        return result;
    }

    // ШАГ 6
    public static boolean isPalindrome(String text) {
        StringBuilder clean = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                clean.append(Character.toLowerCase(c));
            }
        }
        String forward = clean.toString();
        String backward = clean.reverse().toString();
        return forward.equals(backward);
    }

    // ШАГ 7
    public static Map<String, Integer> wordFrequency(String text) {
        Map<String, Integer> counts = new HashMap<>();
        for (String word : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!word.isEmpty()) {
                counts.merge(word, 1, Integer::sum);
            }
        }
        return counts;
    }
}
