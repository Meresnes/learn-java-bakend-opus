package project01;

import java.io.PrintStream;

/**
 * МИНИ-ПРОЕКТ 1, ЭТАП 6. Консольное приложение.
 *
 * Описание этапа: projects/01-library-analyzer/README.md → «Этап 6»
 * Проверка:       ./gradlew :p01-library-analyzer:test --tests "*Stage6*"
 * Запуск:         ./gradlew :p01-library-analyzer:run --args="data top-books 3"
 */
public class App {

    /** Готовый код: точка входа. Вся логика — в методе run, чтобы её можно было проверить тестом. */
    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 6. run — выполнить команду и вернуть код завершения.
    // ════════════════════════════════════════════════════════════════
    public static int run(String[] args, PrintStream out, PrintStream err) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 6 ещё не сделан");
    }
}
