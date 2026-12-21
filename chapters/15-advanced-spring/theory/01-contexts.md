# Урок 1. Модули и иерархия контекстов

## Как проходить урок

Открой [Modules.java](../exercises/src/main/java/course/ch15/Modules.java) и [ModulesTest.java](../exercises/src/test/java/course/ch15/ModulesTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest"
~~~

В главе 06 все бины жили в одном контейнере. Представь два интерфейса к одному справочнику — внутренний и партнёрский. Им нужен общий каталог и разные подписи. Создадим корневой контекст и два дочерних. В заданиях владелец готового контекста закрывает его сам. В тестах эту роль выполняет try-with-resources.

## Карта объектов

~~~text
             root
       Catalog, label
           /      \
      partner A   partner B
      Card, label Card, label
~~~

Проведи эксперимент на бумаге. Для каждого из трёх контекстов отметь, где находится ближайший `label`. Затем повтори для `Catalog`. Это два разных вопроса — есть ли локальное определение и доступен ли объект вообще. В тестах `isSameAs` сравнивает ссылки, как `===` для объектов в JS.

---

## Шаг 1. Регистрация до запуска

### Теория

#### Что делает refresh

В Boot контекст подготавливает SpringApplication. Без Boot видны две фазы. Сначала регистрируем классы или фабрики. Затем refresh обрабатывает конфигурации, подключает инфраструктуру и создаёт обычные singleton-бины.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;

public class Demo {
    public static void main(String[] args) throws Exception {
        try (var c = new AnnotationConfigApplicationContext()) {
            c.registerBean("region", String.class, () -> "EU");
            System.out.println(c.isActive());
            c.refresh();
            System.out.println(c.getBean("region"));
        }
    }
}
~~~

**Вывод**

~~~text
false
EU
~~~

Пустой конструктор удобен для пошаговой настройки. Конструктор с классами конфигурации сразу выполняет refresh. Повторный refresh у этого вида контекста вызовет ошибку.

#### Коротко

Конфигурируй AnnotationConfigApplicationContext до единственного refresh.

### Задание

В `Modules.java` найди `// ШАГ 1` и метод `register`. Подключи к пустому контексту DataModule. Оставь запуск вызывающему коду.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| после register | контекст ещё не активен |
| после запуска | доступен catalog |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest.step01*"
~~~

---

## Шаг 2. Сборка приложения из модулей

### Теория

#### Явное подключение через @Import

Модуль Gradle делает классы доступными компилятору. Чтобы Spring создал их экземпляры, нужны определения бинов. @Import подключает выбранные конфигурации и обычные классы без сканирования всего дерева пакетов.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

public class Demo {
    static class Clock {
        int hour() { return 9; }
    }

    @Configuration(proxyBeanMethods = false)
    @Import(Clock.class)
    static class Shop {}

    public static void main(String[] args) throws Exception {
        try (var c = new AnnotationConfigApplicationContext(Shop.class)) {
            System.out.println(c.getBean(Clock.class).hour());
        }
    }
}
~~~

**Вывод**

~~~text
9
~~~

Сравни с import в TypeScript. Java import лишь сокращает имя класса в файле. Spring @Import читает контейнер. При proxyBeanMethods=false не вызывай соседние методы @Bean ради получения singleton, запрашивай зависимости параметрами.

#### Коротко

Наличие класса в classpath само по себе не регистрирует бин.

### Задание

В `Modules.java` найди `// ШАГ 2` и метод `combined`. Верни готовый единый контекст из DataModule и WebModule. Карточка должна получить каталог через конструктор.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| show(7) | Товар 7 |
| запрос WebModule | бин конфигурации |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest.step02*"
~~~

---

## Шаг 3. Общий родитель

### Теория

#### Бин из готового значения

У registerBean есть перегрузка с именем, типом и Supplier. Фабрику вызывает контейнер. Это удобно для значений, полученных при запуске. Имя позволяет различать несколько бинов одного типа.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;

public class Demo {
    public static void main(String[] args) throws Exception {
        try (var c = new AnnotationConfigApplicationContext()) {
            c.registerBean("currency", String.class, () -> "EUR");
            c.registerBean("country", String.class, () -> "DE");
            c.refresh();
            System.out.println(c.getBean("currency", String.class));
        }
    }
}
~~~

**Вывод**

~~~text
EUR
~~~

Два getBean по одному имени по умолчанию получают тот же singleton в пределах контекста. Если добавить второй String, поиск только по типу может стать неоднозначным.

#### Коротко

Имя помогает выбрать конкретную зависимость среди нескольких одного типа.

### Задание

В `Modules.java` найди `// ШАГ 3` и метод `root`. Верни запущенный корневой контекст с DataModule и строковым бином label со значением Основной. Карточки в нём быть не должно.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| label | Основной |
| число Card | 0 |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest.step03*"
~~~

---

## Шаг 4. Дочерний интерфейс

### Теория

#### Направление поиска

setParent задаёт вышестоящий контейнер. Если зависимости нет локально, поиск может подняться к родителю. Назад к дочерним контейнерам родитель не ходит. Это похоже на чтение значения ближайшего React Context выше по дереву.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;

public class Demo {
    public static void main(String[] args) throws Exception {
        try (var a = new AnnotationConfigApplicationContext();
             var b = new AnnotationConfigApplicationContext()) {
            a.registerBean("currency", String.class, () -> "EUR");
            a.refresh();
            b.setParent(a);
            b.refresh();
            System.out.println(b.containsBean("currency"));
            System.out.println(b.containsLocalBean("currency"));
        }
    }
}
~~~

**Вывод**

~~~text
true
false
~~~

containsBean ищет и у предков, containsLocalBean ограничен текущим контейнером. getBeansOfType тоже локален. Закрывай дочерние контексты раньше общего родителя.

#### Коротко

Общие зависимости видны сверху вниз, поиск идёт снизу вверх.

### Задание

В `Modules.java` найди `// ШАГ 4` и метод `child`. Подключи WebModule в отдельном дочернем контексте. Он должен использовать родительский каталог. Закрытие дочернего контекста оставляет родителя активным.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| child.catalog | экземпляр из root |
| root.Card | отсутствует |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest.step04*"
~~~

---

## Шаг 5. Локальная настройка

### Теория

#### Перекрытие имени

Дочернее определение может скрыть родительское с тем же именем. Это полезно, когда два интерфейса должны по-разному показывать одну величину.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;

public class Demo {
    public static void main(String[] args) throws Exception {
        try (var a = new AnnotationConfigApplicationContext();
             var b = new AnnotationConfigApplicationContext()) {
            a.registerBean("unit", String.class, () -> "km");
            a.refresh();
            b.setParent(a);
            b.registerBean("unit", String.class, () -> "mi");
            b.refresh();
            System.out.println(b.getBean("unit"));
            System.out.println(a.getBean("unit"));
        }
    }
}
~~~

**Вывод**

~~~text
mi
km
~~~

Зависимости уже созданного родительского сервиса не изменятся. Чтобы сервис использовал локальную настройку, создай сам сервис в дочернем контексте. Соседние ветви не видят определения друг друга.

#### Коротко

Дочернее определение меняет поиск только в своей ветви.

### Задание

В `Modules.java` найди `// ШАГ 5` и метод `partner`. Верни дочерний контекст с WebModule и переданной подписью label. У каждого партнёра своя карточка и подпись. Каталог остаётся общим.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| партнёры A и B | разные подписи |
| root.label | Основной |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*ModulesTest.step05*"
~~~

## Что запомнить

- Конфигурируй AnnotationConfigApplicationContext до единственного refresh.
- Наличие класса в classpath само по себе не регистрирует бин.
- Имя помогает выбрать конкретную зависимость среди нескольких одного типа.
- Общие зависимости видны сверху вниз, поиск идёт снизу вверх.
- Дочернее определение меняет поиск только в своей ветви.

## Почитать глубже

- [Spring Framework 5.3 — контейнер, события и AOP](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/core.html)
