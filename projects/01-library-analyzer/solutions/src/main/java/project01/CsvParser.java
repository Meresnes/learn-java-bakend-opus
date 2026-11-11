package project01;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** ЭТАЛОН, этап 1. */
public class CsvParser {

    public static List<List<String>> parse(List<String> lines, int expectedColumns) {
        List<List<String>> rows = new ArrayList<>();
        boolean headerSkipped = false;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (!headerSkipped) {          // первая содержательная строка — заголовок
                headerSkipped = true;
                continue;
            }
            String[] parts = line.split(";", -1);
            if (parts.length != expectedColumns) {
                throw new DataException("Line " + (i + 1) + ": expected " + expectedColumns
                        + " columns but found " + parts.length);
            }
            rows.add(Arrays.stream(parts).map(String::strip).toList());
        }
        return rows;
    }
}
