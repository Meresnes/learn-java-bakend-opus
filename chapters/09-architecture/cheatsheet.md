# Шпаргалка · Глава 09

## Слои

```
web        → принять запрос, вызвать сервис, вернуть DTO
service    → бизнес-правила, транзакции
repository → хранение данных
domain     → модели (ни от кого не зависит)
api / dto  → форма данных на границе
```

Зависимости только вниз. Контроллер ↛ репозиторий. Домен ↛ кто угодно.

## ArchUnit

```java
JavaClasses classes = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("com.example");

noClasses().that().resideInAPackage("..web..")
        .should().dependOnClassesThat().resideInAPackage("..repository..")
        .check(classes);
```

## MapStruct

```kotlin
implementation("org.mapstruct:mapstruct:1.6.3")
annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
```

```java
@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)          // componentModel = "spring" — бин
public interface BookMapper {

    @Mapping(target = "authorName", source = "author.name")
    @Mapping(target = "price", source = "priceCents", qualifiedByName = "rubles")
    BookResponse toResponse(Book book);

    List<BookResponse> toResponses(List<Book> books);

    @Named("rubles")
    default String rubles(long cents) { return BigDecimal.valueOf(cents, 2).toPlainString(); }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void applyPatch(BookPatch patch, @MappingTarget Book book);
}

BookMapper mapper = Mappers.getMapper(BookMapper.class);
```

## Паттерны

```java
// Стратегия
interface Discount { long apply(long price); }
Discount half = price -> price / 2;

// Фабрика
static Discount fromCode(String code) { return switch (...) { ... }; }

// Строитель
Invoice invoice = Invoice.builder().customer("Ann").line("Dune", 1500, 2).build();
public static final class Builder {
    public Builder customer(String c) { this.customer = c; return this; }
    public Invoice build() { /* проверки */ return new Invoice(this); }
}

// Шаблонный метод
abstract class Exporter {
    public final String export(Invoice i) { return header(i) + ... + footer(i); }
    protected abstract String header(Invoice i);
}

// Адаптер
class BankAdapter implements PaymentProcessor {
    private final LegacyGateway gateway;
    public PaymentResult pay(String acc, long cents) { int code = gateway.makePayment(acc, cents / 100.0); ... }
}
```

## Признаки проблем

| Признак | Что сделать |
|---|---|
| логика и SQL в контроллере | перенести в сервис и репозиторий |
| сущность в ответе API | DTO + маппер |
| `toDto()` в сущности | маппер снаружи |
| одинаковый `switch` по типу в нескольких местах | стратегия + фабрика |
| конструктор с шестью параметрами | строитель |
| копия алгоритма с мелкими отличиями | шаблонный метод |
| чужие коды ошибок по всему проекту | адаптер |
