package course.ch15;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

public class Modules {
    public static class Catalog {
        public String find(String code) {
            return "Товар " + code;
        }
    }

    public static class Card {
        private final Catalog catalog;

        public Card(Catalog catalog) {
            this.catalog = catalog;
        }

        public String show(String code) {
            return catalog.find(code);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class DataModule {
        @Bean public Catalog catalog() { return new Catalog(); }
    }

    @Configuration(proxyBeanMethods = false)
    @Import(Card.class)
    public static class WebModule {}

    // ШАГ 1 · Регистрация до запуска ───────────────────────────
    /**
     * Подключи к пустому контексту DataModule. Оставь запуск вызывающему коду.
     * Пример. после register ⇒ контекст ещё не активен / после запуска ⇒ доступен catalog.
     * Подсказка. Сборка описаний и создание объектов происходят в разное время.
     */
    public void register(AnnotationConfigApplicationContext context) {
        context.register(DataModule.class);
    }

    // ШАГ 2 · Сборка приложения из модулей ───────────────────────────
    /**
     * Верни готовый единый контекст из DataModule и WebModule. Карточка должна получить каталог через конструктор.
     * Пример. show(7) ⇒ Товар 7 / запрос WebModule ⇒ бин конфигурации.
     * Подсказка. Проверь, откуда берётся каждая зависимость Card.
     */
    public AnnotationConfigApplicationContext combined() {
        var c = new AnnotationConfigApplicationContext();
        register(c);
        c.register(WebModule.class);
        c.refresh();
        return c;
    }

    // ШАГ 3 · Общий родитель ───────────────────────────
    /**
     * Верни запущенный корневой контекст с DataModule и строковым бином label со значением Основной. Карточки в нём быть не должно.
     * Пример. label ⇒ Основной / число Card ⇒ 0.
     * Подсказка. В родителе остаются зависимости, общие для всех интерфейсов.
     */
    public AnnotationConfigApplicationContext root() {
        var root = new AnnotationConfigApplicationContext();
        register(root);
        root.registerBean("label", String.class, () -> "Основной");
        root.refresh();
        return root;
    }

    // ШАГ 4 · Дочерний интерфейс ───────────────────────────
    /**
     * Подключи WebModule в отдельном дочернем контексте. Он должен использовать родительский каталог. Закрытие дочернего контекста оставляет родителя активным.
     * Пример. child.catalog ⇒ экземпляр из root / root.Card ⇒ отсутствует.
     * Подсказка. Не создавай второй экземпляр общего сервиса.
     */
    public AnnotationConfigApplicationContext child(AnnotationConfigApplicationContext root) {
        var child = new AnnotationConfigApplicationContext();
        child.setParent(root);
        child.register(WebModule.class);
        child.refresh();
        return child;
    }

    // ШАГ 5 · Локальная настройка ───────────────────────────
    /**
     * Верни дочерний контекст с WebModule и переданной подписью label. У каждого партнёра своя карточка и подпись. Каталог остаётся общим.
     * Пример. партнёры A и B ⇒ разные подписи / root.label ⇒ Основной.
     * Подсказка. Локальное имя не должно менять настройки родителя.
     */
    public AnnotationConfigApplicationContext partner(AnnotationConfigApplicationContext root, String label) {
        var child = new AnnotationConfigApplicationContext();
        child.setParent(root);
        child.register(WebModule.class);
        child.registerBean("label", String.class, () -> label);
        child.refresh();
        return child;
    }
}
