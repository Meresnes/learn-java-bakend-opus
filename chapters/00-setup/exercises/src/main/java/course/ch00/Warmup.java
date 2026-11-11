package course.ch00;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * УРОК 2. Java для JS/TS-разработчика.
 *
 * Теория и задания к каждому шагу: chapters/00-setup/theory/02-java-for-js-devs.md
 * Проверка одного шага:  ./gradlew :ch00-setup:test --tests "*WarmupTest.step01*"
 * Проверка всего урока:  ./gradlew :ch00-setup:test --tests "*WarmupTest"
 *
 * В каждом шаге: удали строку с throw и напиши на её месте свой код.
 */
public class Warmup {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. Метод greet: приветствие по имени.
    //   "Ann" → "Hello, Ann!"     null или пробелы → "Hello, stranger!"
    // ════════════════════════════════════════════════════════════════
    public static String greet(String name) {
        // твой код здесь ↓

        if (name != null && !name.isBlank()) {
            return "Hello, " + name.strip() + "!";
        }

        return "Hello, stranger!";
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Метод sumEven: сумма чётных чисел массива.
    //   {1, 2, 3, 4} → 6
    // ════════════════════════════════════════════════════════════════
    public static int sumEven(int[] numbers) {
        // твой код здесь ↓
        int summ = 0;

        for(int i : numbers) {
            if (i % 2 == 0) {
                summ += i;
            }
        }
        return summ;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. ИСПРАВЬ БАГ в методе average: среднее арифметическое.
    //   Сейчас average(List.of(1, 2)) возвращает 1.0, а должно быть 1.5.
    //   Код уже написан, нужно найти и исправить одну строку.
    // ════════════════════════════════════════════════════════════════
    public static double average(List<Integer> numbers) {
        if (numbers.isEmpty()) {
            return 0;
        }
        float sum = 0;
        for (int n : numbers) {
            sum += n;
        }
        return sum / numbers.size();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. ИСПРАВЬ БАГ в методе sameLogin: совпадают ли логины.
    //   Сравнение без учёта регистра; если a или b равен null → false.
    //   Перепиши тело метода.
    // ════════════════════════════════════════════════════════════════
    public static boolean sameLogin(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. Метод fizzBuzz: список строк для чисел от 1 до n.
    //   fizzBuzz(5) → ["1", "2", "Fizz", "4", "Buzz"]
    // ════════════════════════════════════════════════════════════════
    public static List<String> fizzBuzz(int n) {
        List<String> result = new ArrayList<String>();

        String all = "FizzBuzz";
        String three = "Fizz";
        String five = "Buzz";

        for (int i = 1; i <= n; i++) {
            String valueString = String.valueOf(i);

            if (i % 5 == 0 && i % 3 == 0 ){
                result.add(all);
            } else if (i % 3 == 0) {
                result.add(three);
            } else if (i % 5 == 0) {
                result.add(five);
            } else {
              result.add(valueString);
            }
        }

        return result;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. Метод isPalindrome: читается ли строка одинаково в обе стороны
    //   (учитываются только буквы и цифры, регистр не важен).
    //   "Racecar" → true     "hello" → false
    // ════════════════════════════════════════════════════════════════
    public static boolean isPalindrome(String text) {
        // твой код здесь ↓
        StringBuilder reversedText = new StringBuilder();
        StringBuilder commonText = new StringBuilder();

        for (char i : text.trim().toCharArray()) {
            if (Character.isLetterOrDigit(i)) {
                reversedText.append(Character.toLowerCase(i));
                commonText.append(Character.toLowerCase(i));
            }
        }

        return commonText.toString().equalsIgnoreCase(reversedText.reverse().toString());
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 7 ★. Метод wordFrequency: сколько раз встречается каждое слово.
    //   "Java, java! JS?" → {"java"=2, "js"=1}
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Integer> wordFrequency(String text) {
        Map<String, Integer> counterMap = new HashMap<>();
        // твой код здесь ↓
        String[] wordsArray = text.split("[^\\p{L}\\p{N}]+");

        for (String w : wordsArray) {
            String word = w.toLowerCase();

            counterMap.put(word, counterMap.containsKey(word) ? counterMap.get(word) + 1 : 1 );
        }

        return counterMap;
    }
}
