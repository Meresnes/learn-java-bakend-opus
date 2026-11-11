package course.ch02.comparators;

// ════════════════════════════════════════════════════════════════
// ШАГ 5. Version — версия MAJOR.MINOR.PATCH: разбор строки и сравнение.
// ════════════════════════════════════════════════════════════════
public record Version(int major, int minor, int patch) implements Comparable<Version> {

    public static Version parse(String text) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    @Override
    public int compareTo(Version other) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
