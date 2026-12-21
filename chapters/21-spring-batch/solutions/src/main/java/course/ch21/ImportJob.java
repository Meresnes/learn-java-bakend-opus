package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;

public class ImportJob {
    public static class InvalidRow extends RuntimeException {}
    public static class Temporary extends RuntimeException {}

    // ШАГ 1 · Идентичность запуска ───────────────────────────
    /**
     * Верни параметры с идентифицирующим ключом file. Для одной версии файла результат должен быть стабильным.
     * Пример — x дважды ⇒ равные параметры / x и y ⇒ разные параметры.
     * Подсказка — Случайная метка времени мешает возобновлению.
     */
    public JobParameters params(String file) {
        return new JobParametersBuilder().addString("file", file).toJobParameters();
    }

    // ШАГ 2 · Преобразование строки ───────────────────────────
    /**
     * Верни обработчик строк. Удали крайние пробелы, приведи код к верхнему регистру независимо от языка ОС, пустую строку отклони через InvalidRow.
     * Пример —  ab ⇒ AB / пробелы ⇒ InvalidRow.
     * Подсказка — Отфильтрованная строка и отклонённая строка учитываются по-разному.
     */
    public ItemProcessor<String,String> normalize() {
        return value -> {
            String code = value.strip();
            if (code.isEmpty()) throw new InvalidRow();
            return code.toUpperCase(Locale.ROOT);
        };
    }

    // ШАГ 3 · Запись порции ───────────────────────────
    /**
     * Верни запись порции кодов в product. Для нового кода writes по умолчанию равен 1, для уже существующего увеличь его на 1. Не создавай второй товар с тем же ключом.
     * Пример — A, B, B ⇒ две строки / writes для B ⇒ 2.
     * Подсказка — Счётчик нужен, чтобы заметить повторную обработку.
     */
    public ItemWriter<String> writer(JdbcTemplate db) {
        return codes -> {
            for (String code : codes) {
                db.update("insert into product(code) values (?) on conflict(code) "
                        + "do update set writes=product.writes+1", code);
            }
        };
    }

    // ШАГ 4 · Политика ошибок ───────────────────────────
    /**
     * Собери шаг с порцией 2, переданными источником и обработчиком, писателем из шага 3. Для Temporary разреши до трёх попыток, для InvalidRow один пропуск на шаг. Остальные ошибки останавливают импорт.
     * Пример — одна временная ошибка ⇒ повтор / одна плохая строка ⇒ один skip.
     * Подсказка — Лимит пропусков относится ко всему шагу.
     */
    public Step step(BatchRuntime rt, Rows input, ItemProcessor<String,String> processor) {
        return rt.steps.get("writeProducts").<String,String>chunk(2)
                .reader(input).processor(processor).writer(writer(rt.db))
                .faultTolerant().retry(Temporary.class).retryLimit(3)
                .skip(InvalidRow.class).skipLimit(1).build();
    }

    // ШАГ 5 · Перезапуск после отката ───────────────────────────
    /**
     * Запусти задание catalog с одним шагом и переданным обработчиком. Для повторной попытки используй прежнюю идентичность и новый читатель Rows. Верни попытку запуска. После сбоя на D повтор не должен записать A и B снова.
     * Пример — сбой на D ⇒ сохранены A,B / restart ⇒ все четыре записаны один раз.
     * Подсказка — Не меняй имя шага между попытками.
     */
    public JobExecution run(BatchRuntime rt, String file, List<String> rows, ItemProcessor<String,String> processor) throws Exception {
        Step step = step(rt, new Rows(rows), processor);
        Job job = rt.jobs.get("catalog").start(step).build();
        return rt.launcher.run(job, params(file));
    }
}
