# Шпаргалка · Глава 06

## Внедрение через конструктор

```java
@Service
public class BorrowService {
    private final BookRepository books;
    private final Notifier notifier;

    public BorrowService(BookRepository books, Notifier notifier) {   // контейнер передаст бины
        this.books = books;
        this.notifier = notifier;
    }
}
```

## Конфигурация

```java
@Configuration
@ComponentScan("course.ch06.spring")
@PropertySource("classpath:ch06/library.properties")
public class AppConfig {

    @Bean
    public Clock clock() {                     // бин из чужого класса
        return Clock.systemDefaultZone();
    }
}
```

## Стереотипы

| Аннотация | Для чего |
|---|---|
| `@Component` | любой бин |
| `@Service` | бизнес-логика |
| `@Repository` | доступ к данным |
| `@RestController` | HTTP (глава 07) |

## Выбор реализации

```java
@Component @Primary class EmailNotifier implements Notifier { }      // по умолчанию

public AlertService(@Qualifier("smsNotifier") Notifier notifier)     // конкретный бин по имени
public BroadcastService(List<Notifier> notifiers)                    // все бины типа
```

## Настройки

```java
public LoanPolicy(@Value("${library.loan-days}") int loanDays,
                  @Value("${library.max-books:3}") int maxBooks)     // :3 — по умолчанию
```

## Профили, области видимости, жизненный цикл

```java
@Component @Profile("dev")        class ConsoleNotifier { }
@Component @Profile("!prod")      class FakeGateway { }
@Component @Scope("prototype")    class LoanBasket { }

@PostConstruct public void load()  { }     // jakarta.annotation
@PreDestroy    public void close() { }
```

## Контейнер вручную (без Spring Boot)

```java
try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
    BorrowService service = context.getBean(BorrowService.class);
}

var context = new AnnotationConfigApplicationContext();
context.getEnvironment().setActiveProfiles("dev");
context.register(AppConfig.class);
context.refresh();
```

## Ошибки при старте

| Конец сообщения | Что делать |
|---|---|
| `No qualifying bean of type 'X' available` | добавить аннотацию, проверить пакет сканирования |
| `expected single matching bean but found 2` | `@Primary`, `@Qualifier` или `List<X>` |
| `Could not resolve placeholder 'x'` | добавить ключ в настройки или значение по умолчанию |

## Ловушки

| Ловушка | Правильно |
|---|---|
| `new` сервиса внутри другого сервиса | внедрение через конструктор |
| `@Autowired` на поле | конструктор и `final` поля |
| данные пользователя в поле singleton-бина | хранить в объектах запроса, не в бине |
| тяжёлая работа в конструкторе | `@PostConstruct` |
| `LocalDate.now()` внутри логики | внедрённый `Clock` |
