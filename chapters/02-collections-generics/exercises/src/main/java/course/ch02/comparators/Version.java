package course.ch02.comparators;

import java.util.ArrayList;

// ════════════════════════════════════════════════════════════════
// ШАГ 5. Version — версия MAJOR.MINOR.PATCH: разбор строки и сравнение.
// ════════════════════════════════════════════════════════════════
public record Version(int major, int minor, int patch) implements Comparable<Version> {

    public static Version parse(String text) {
        ArrayList<Integer> res = new ArrayList<>();

        for (String i : text.split(".")){
            if (i.startsWith("-")) {
                throw new IllegalArgumentException("Error");
            }

            res.add(Integer.valueOf(i));
        }

        return new Version(res.get(0), res.get(1), res.get(2));
    }

    @Override
    public int compareTo(Version other) {
        int majorCompare = Integer.compare(this.major, other.major);

        if (majorCompare != 0){
            return majorCompare;
        }
        int minorCompare = Integer.compare(this.minor, other.minor);

        if (minorCompare != 0){
            return majorCompare;
        }

        return Integer.compare(this.patch, other.patch);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
