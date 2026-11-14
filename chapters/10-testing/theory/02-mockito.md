# Урок 2. Mockito: тесты сервиса без базы

Сервис зависит от хранилищ, отправки писем, часов. В unit-тесте эти зависимости заменяют **моками** — объектами-подделками, которыми управляет тест. Так проверяется только логика сервиса: быстро, без базы и без сети. В уроке 3 шага: моки, которые возвращают данные; проверка вызовов; перехват аргументов.

## Как проходить урок

- Проверяемый код: [`LoanService.java`](../shared/src/main/java/course/ch10/loans/LoanService.java), правила выдачи — в его Javadoc. Зависимости — интерфейсы `BookCatalog`, `LoanStore`, `Notifier` и `Clock`; реализаций у интерфейсов нет, в тестах они не нужны.
- Твои тесты: [`exercises/src/test/java/course/ch10/loans/`](../exercises/src/test/java/course/ch10/loans/).
- Проверка работает так же, как в уроке 1: тесты проходят на правильном коде и падают на мутантах.
- Эталон: [`solutions/src/test/java/course/ch10/loans/`](../solutions/src/test/java/course/ch10/loans/).

---

## Шаг 1. Мок возвращает данные

### Теория

Mockito входит в `spring-boot-starter-test`. Моки создаются аннотацией `@Mock`, если класс теста подключает расширение Mockito:

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orders;          // мок интерфейса: все методы ничего не делают

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(orders);  // зависимость — через конструктор (глава 06)
    }

    @Test
    void findsOrder() {
        when(orders.findById(1L)).thenReturn(Optional.of(new Order(1L, "Ann")));   // «если спросят — ответь»

        assertThat(service.customerOf(1L)).isEqualTo("Ann");
    }
}
```

- `when(вызов).thenReturn(значение)` — что вернуть на конкретный вызов. Без настройки мок возвращает «пустое» значение: `null`, `0`, `false`, пустой `Optional` или коллекцию.
- `thenThrow(исключение)` — бросить исключение.
- `thenAnswer(call -> ...)` — вычислить ответ по аргументам. Пример: «вернуть сохранённый объект с выданным id» — `call.getArgument(0)`.
- Сопоставители аргументов: `any()`, `eq(5)`, `anyLong()`. Если в одном вызове есть сопоставитель, все аргументы должны быть сопоставителями.

`MockitoExtension` строгий: если тест настроил ответ, который так и не понадобился, тест упадёт с `UnnecessaryStubbingException`. Это защита от лишнего кода в тестах.

**Время.** Код, который берёт «сегодня» сам, не протестировать: результат зависит от дня запуска. Поэтому `LoanService` получает `Clock`. В тесте подставляют часы, которые всегда показывают одно время:

```java
Clock march1 = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);
```

Аналогия из фронтенда: `vi.fn().mockReturnValue(...)` и `vi.useFakeTimers()`.

### Задание

Открой [`LoanServiceStubbingTest.java`](../exercises/src/test/java/course/ch10/loans/LoanServiceStubbingTest.java). Напиши тесты метода `borrow`, которые проверяют **результат** и **исключения**:

- успешная выдача возвращает сохранённую выдачу: с id от хранилища, сроком и статусом по правилам;
- книги нет в каталоге;
- у книги нет свободных экземпляров.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант со сроком выдачи 7 дней | хотя бы один тест падает |
| мутант, который выдаёт книгу без свободных экземпляров | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson2Check.step01*"
```

---

## Шаг 2. Проверка вызовов

### Теория

Часть поведения сервиса не видна в результате: отправил ли он письмо, сохранил ли что-то. Это проверяют по вызовам моков:

```java
verify(mailer).send("ann@mail.com", "Order 1 shipped");    // был вызван ровно один раз с такими аргументами
verify(orders, never()).save(any());                       // не был вызван ни разу
verify(mailer, times(2)).send(anyString(), anyString());
verifyNoInteractions(mailer);                              // к моку вообще не обращались
```

Особенно важно проверять, что при ошибке **ничего не случилось**: не сохранилось наполовину, не ушло письмо. Такие ошибки дорого обходятся в продакшене, а увидеть их можно только через `verify`.

Не стоит проверять каждый вызов подряд: тест, который повторяет реализацию построчно, ломается при любом рефакторинге. Проверяй то, что важно для поведения: побочные эффекты, видимые снаружи.

### Задание

Открой [`LoanServiceVerifyTest.java`](../exercises/src/test/java/course/ch10/loans/LoanServiceVerifyTest.java). Напиши тесты, которые проверяют **побочные эффекты** `borrow`:

- после успешной выдачи читатель получает уведомление с правильными данными;
- при отказе из-за отсутствия свободных экземпляров ничего не сохраняется и уведомления нет.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, который не отправляет уведомление | хотя бы один тест падает |
| мутант, который при отказе успевает всё сохранить | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson2Check.step02*"
```

---

## Шаг 3. Перехват аргументов

### Теория

Иногда важно не только **что** метод мока вызван, но и **с каким объектом**, а объект создаётся внутри сервиса. Его перехватывают `ArgumentCaptor`:

```java
@Captor
private ArgumentCaptor<Order> savedOrder;

@Test
void savesPaidOrder() {
    service.pay(1L);

    verify(orders).save(savedOrder.capture());
    assertThat(savedOrder.getValue().status()).isEqualTo(Status.PAID);
}
```

Зачем это нужно, если метод возвращает результат? Результат может прийти **из мока** (`thenReturn`), и тогда он ничего не говорит о том, что сервис на самом деле передал в хранилище. Ошибка «сохранили не то» останется незамеченной.

У record есть `equals` по всем полям, поэтому перехваченный record удобно сравнивать целиком: `isEqualTo(new Order(...))`.

### Задание

Открой [`LoanServiceCaptorTest.java`](../exercises/src/test/java/course/ch10/loans/LoanServiceCaptorTest.java). Напиши тесты, которые проверяют, **что именно** сохраняет `borrow`:

- книгу с изменённым числом свободных экземпляров;
- новую выдачу со всеми полями.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, который не уменьшает число свободных экземпляров | хотя бы один тест падает |
| мутант, который путает в выдаче книгу и читателя | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson2Check.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch10-testing:test --tests "*Lesson2Check"
```

Сравни с [эталоном](../solutions/src/test/java/course/ch10/loans/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Mockito |
|---|---|
| создать мок | `@Mock` + `@ExtendWith(MockitoExtension.class)` |
| вернуть значение | `when(mock.method(args)).thenReturn(value)` |
| вычислить ответ | `thenAnswer(call -> ...)`, `call.getArgument(0)` |
| бросить исключение | `thenThrow(...)` |
| был вызван | `verify(mock).method(args)` |
| не был вызван | `verify(mock, never()).method(any())`, `verifyNoInteractions(mock)` |
| перехватить аргумент | `@Captor ArgumentCaptor<T>` + `verify(mock).method(captor.capture())` |
| фиксированное время | `Clock.fixed(...)` |

Моки — для зависимостей, которые медленные, внешние или ещё не написаны. Сам тестируемый класс не мокают.

## Почитать глубже (необязательно)

- Mockito documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html
- Baeldung — Mockito Series: https://www.baeldung.com/mockito-series
- Martin Fowler — Mocks Aren't Stubs: https://martinfowler.com/articles/mocksArentStubs.html
