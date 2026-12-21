package course.ch15;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.aopalliance.intercept.MethodInterceptor;
import java.util.*;

public class Audit {
    public interface Writer {
        String save(String code);
        void saveAll(List<String> codes);
    }

    public static class Store implements Writer {
        public String save(String code) {
            if (code.isBlank()) throw new IllegalArgumentException("Пустой код");
            return "ok:" + code;
        }

        public void saveAll(List<String> codes) {
            codes.forEach(this::save);
        }
    }

    public static class Saved {
        public final String code;
        public Saved(String code) { this.code = code; }
    }

    public static class Showcase {
        public final List<String> codes = new ArrayList<>();

        @EventListener
        public void onSaved(Saved event) {
            codes.add(event.code);
        }
    }

    // ШАГ 1 · Граница вызова ───────────────────────────
    /**
     * Верни Spring-прокси над переданным Writer с заданным перехватчиком. Исходный объект должен остаться доступным отдельно.
     * Пример. proxy.save(A) ⇒ ok:A и один перехват / target.save(A) ⇒ без перехвата.
     * Подсказка. Клиент должен вызвать метод у обёртки.
     */
    public Writer wrap(Writer target, MethodInterceptor advice) {
        ProxyFactory factory = new ProxyFactory(target);
        factory.addAdvice(advice);
        return (Writer) factory.getProxy();
    }

    // ШАГ 2 · Журнал при исключении ───────────────────────────
    /**
     * Верни перехватчик, который добавляет start:имяМетода перед вызовом и end:имяМетода при любом завершении. Сохрани результат или исходное исключение, выполни операцию ровно один раз.
     * Пример. save(B) ⇒ start:save, end:save / save с пустым кодом ⇒ те же записи и ошибка.
     * Подсказка. Конец вызова и успех операции означают разные вещи.
     */
    public MethodInterceptor trace(List<String> log) {
        return call -> {
            String name = call.getMethod().getName();
            log.add("start:" + name);
            try {
                return call.proceed();
            } finally {
                log.add("end:" + name);
            }
        };
    }

    // ШАГ 3 · Вызов внутри объекта ───────────────────────────
    /**
     * Исправь пакетную запись. На каждый код должен приходиться отдельный вызов save через переданный Writer. Сохрани порядок и остановись при первой ошибке.
     * Пример. A,B ⇒ две пары записей для save / пустой список ⇒ нет вызовов.
     * Подсказка. Проверь, какой объект стоит слева от точки.
     */
    public void batch(Writer writer, List<String> codes) {
        codes.forEach(writer::save);
    }

    // ШАГ 4 · Подписчик витрины ───────────────────────────
    /**
     * Подключи готовый Showcase к пустому контексту. Запуск выполняет тест. Витрина должна получать только события Saved.
     * Пример. Saved(X) ⇒ [X] / строковое событие ⇒ без изменений.
     * Подсказка. Обработчик должен принадлежать контейнеру.
     */
    public void subscribe(AnnotationConfigApplicationContext context) {
        context.register(Showcase.class);
    }

    // ШАГ 5 · Уведомление об успехе ───────────────────────────
    /**
     * Сохрани код через Writer, верни ответ и опубликуй ровно одно событие Saved с исходным кодом только при успехе. Ошибку передай вызывающему коду.
     * Пример. Y ⇒ ok:Y и Saved(Y) / пробел ⇒ ошибка без события.
     * Подсказка. Не передавай витрине служебный префикс ответа.
     */
    public String publish(Writer writer, String code, ApplicationEventPublisher publisher) {
        String result = writer.save(code);
        publisher.publishEvent(new Saved(code));
        return result;
    }
}
