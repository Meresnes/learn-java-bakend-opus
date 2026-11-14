# Урок 3. Несколько реализаций и настройки

В настоящем приложении у одного интерфейса часто несколько реализаций: отправка по e-mail, по SMS, push-уведомлением. Контейнеру нужно объяснить, какую из них кому давать. А ещё бинам нужны настройки из файла: срок выдачи, название библиотеки, адрес почтового сервера. В уроке 4 шага.

## Как проходить урок

- Работаешь с файлами пакета [`notify/`](../exercises/src/main/java/course/ch06/notify/).
- Готовые классы в [`shared/.../notify/`](../shared/src/main/java/course/ch06/notify/): конфигурация `NotifyConfig`, бины `SmsNotifier` и `PushNotifier`, сервис квитанций `ReceiptService`. Файл настроек: [`library.properties`](../shared/src/main/resources/ch06/library.properties).
- Все тесты урока запускают один и тот же контейнер. Пока он не стартует (шаг 1), красными будут все тесты урока.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ManyImplementationsTest.java`](../exercises/src/test/java/course/ch06/ManyImplementationsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../notify/`](../solutions/src/main/java/course/ch06/notify/).

---

## Шаг 1. Реализация по умолчанию

### Теория

В пакете урока три бина, реализующих `Notifier`: `EmailNotifier`, `SmsNotifier`, `PushNotifier`. Сервису квитанций нужен один `Notifier`. Контейнер находит три подходящих бина, не может выбрать и отказывается стартовать:

```
NoUniqueBeanDefinitionException: No qualifying bean of type 'Notifier' available:
expected single matching bean but found 3: emailNotifier,pushNotifier,smsNotifier
```

Обрати внимание на имена: у бина, найденного сканированием, имя — это имя класса с маленькой буквы.

Самый простой выход — объявить одну из реализаций **основной**. Её контейнер выберет всегда, когда кандидатов несколько и никаких других указаний нет:

```java
@Component
@Primary
public class CardPayment implements Payment { ... }
```

### Задание

В этом шаге нужно исправить конфигурацию. Сейчас контейнер урока не стартует. Запусти проверку шага и прочитай конец сообщения об ошибке.

Сделай так, чтобы во всех местах, где нужен «какой-нибудь» отправитель и никаких уточнений нет, использовалась отправка по e-mail. Код классов менять не нужно.

Что должно получиться:

| Действие | Результат |
|---|---|
| контейнер урока | стартует |
| `ReceiptService.sendReceipt("ann", "Dune")` | сообщение `ann: Receipt: Dune` у бина `EmailNotifier`, у SMS пусто |

### Проверка

```bash
./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest.step01*"
```

---

## Шаг 2. Конкретная реализация по имени

### Теория

Иногда «по умолчанию» не подходит: конкретному сервису нужна конкретная реализация. Например, срочное оповещение должно прийти по SMS, даже если основной канал — почта.

Для этого параметр конструктора помечают `@Qualifier` с именем нужного бина:

```java
public OrderService(@Qualifier("cashPayment") Payment payment) {
    this.payment = payment;
}
```

`@Qualifier` сильнее, чем `@Primary`: если он указан, контейнер берёт именно этот бин.

Имя бина пишется строкой, и опечатку компилятор не заметит. Контейнер же сообщит о ней при старте: бина с таким именем нет.

### Задание

Открой `AlertService.java`. Срочные оповещения должны уходить только по SMS. Код методов менять не нужно.

Что должно получиться:

| Действие | Результат |
|---|---|
| `AlertService.alert("bob", "Return Dune today")` | сообщение `bob: URGENT: Return Dune today` у `SmsNotifier`, у e-mail пусто |

### Проверка

```bash
./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest.step02*"
```

---

## Шаг 3. Все реализации сразу

### Теория

Бывает нужна не одна реализация, а все. Если параметр конструктора — список, контейнер передаст в него **все** бины подходящего типа:

```java
public NotificationHub(List<Channel> channels) {    // все бины Channel из контейнера
    this.channels = List.copyOf(channels);
}
```

Так же работает `Map<String, Channel>`: ключом будет имя бина.

Этот приём лежит в основе паттерна «плагины»: чтобы добавить новый способ отправки, достаточно написать ещё один класс с `@Component`. Сервис, который рассылает сообщения, менять не придётся. Это принцип открытости/закрытости из главы 01 в действии.

### Задание

Открой `BroadcastService.java`. Найди два блока `// ШАГ 3`.

Сервис рассылки должен стать бином. В конструкторе он получает все способы отправки, какие есть в приложении. Метод `broadcast` отправляет сообщение читателю каждым из них и возвращает, сколько способов было использовано.

Что должно получиться:

| Действие | Результат |
|---|---|
| `broadcast("kate", "Library closed on Monday")` | возвращает `3` |
| | сообщение `kate: Library closed on Monday` есть у e-mail, SMS и push |

### Проверка

```bash
./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest.step03*"
```

---

## Шаг 4. Настройки из файла

### Теория

Значения, которые зависят от среды или могут меняться без перекомпиляции, хранят в файле настроек: адреса серверов, сроки, лимиты. В Spring это обычно `.properties` или `.yml`:

```properties
shop.name=Book Shop
shop.delivery-days=3
```

Класс конфигурации подключает файл аннотацией `@PropertySource`. В `NotifyConfig` это уже сделано. Значение передаётся в бин аннотацией `@Value` на параметре конструктора:

```java
public DeliveryPolicy(@Value("${shop.delivery-days}") int deliveryDays,
                      @Value("${shop.free-from:5000}") int freeFrom) {   // после двоеточия — значение по умолчанию
    ...
}
```

- `${ключ}` — подставить значение из настроек. Если ключа нет и значения по умолчанию нет, контейнер не стартует.
- Значение из файла — всегда текст. Spring сам превращает его в нужный тип параметра: `int`, `boolean`, `Duration`...
- `@Value` можно ставить и на поле, но тогда поле не может быть `final`. Через конструктор надёжнее.

В Spring Boot для группы настроек есть более удобный способ — класс с `@ConfigurationProperties`. Он будет в главе 07.

### Задание

Открой `LoanPolicy.java`. Правила выдачи должны стать бином и получать значения из файла [`library.properties`](../shared/src/main/resources/ch06/library.properties):

| Параметр конструктора | Ключ в файле | Если ключа нет |
|---|---|---|
| название библиотеки | `library.name` | обязателен |
| срок выдачи в днях | `library.loan-days` | обязателен |
| максимум книг на руках | `library.max-books` | 3 |

Код методов менять не нужно.

Что должно получиться:

| Код | Результат |
|---|---|
| `libraryName()` | `"City Library"` |
| `loanDays()` | `21` |
| `maxBooks()` | `3`: в файле этого ключа нет |

### Проверка

```bash
./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest.step04*"
```

---

## Урок пройден

```bash
./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest"
```

Должно быть `passed 4 / 4`. Сравни с [эталоном](../solutions/src/main/java/course/ch06/notify/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| реализация по умолчанию | `@Primary` на классе |
| конкретная реализация | `@Qualifier("имяБина")` на параметре |
| все реализации | параметр `List<Интерфейс>` |
| значение из настроек | `@Value("${ключ}")` на параметре |
| значение по умолчанию | `@Value("${ключ:значение}")` |
| имя бина при сканировании | имя класса с маленькой буквы |

## Почитать глубже (необязательно)

- Spring Framework Reference — Fine-tuning Annotation-based Autowiring with @Primary or @Fallback: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html
- Spring Framework Reference — Using @Value: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/value-annotations.html
- Baeldung — Spring @Qualifier Annotation: https://www.baeldung.com/spring-qualifier-annotation
