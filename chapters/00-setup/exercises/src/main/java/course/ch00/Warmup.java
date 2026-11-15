package course.ch00;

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
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Метод sumEven: сумма чётных чисел массива.
    //   {1, 2, 3, 4} → 6
    // ════════════════════════════════════════════════════════════════
    public static int sumEven(int[] numbers) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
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
        int sum = 0;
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
        return a == b;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. Метод fizzBuzz: список строк для чисел от 1 до n.
    //   fizzBuzz(5) → ["1", "2", "Fizz", "4", "Buzz"]
    // ════════════════════════════════════════════════════════════════
    public static List<String> fizzBuzz(int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. Метод isPalindrome: читается ли строка одинаково в обе стороны
    //   (учитываются только буквы и цифры, регистр не важен).
    //   "Racecar" → true     "hello" → false
    // ════════════════════════════════════════════════════════════════
    public static boolean isPalindrome(String text) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 7 ★. Метод wordFrequency: сколько раз встречается каждое слово.
    //   "Java, java! JS?" → {"java"=2, "js"=1}
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Integer> wordFrequency(String text) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 7 ещё не сделан");
    }
}
