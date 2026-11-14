# Шпаргалка · Глава 10

## JUnit 5 + AssertJ

```java
class FeeTest {
    private final Fee fee = new Fee();                       // новый на каждый тест

    @Test
    void graceIsFree() {
        assertThat(fee.of(3)).isZero();
    }

    @Test
    void negativeIsRejected() {
        assertThatThrownBy(() -> fee.of(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("-1");
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({"3, 0", "4, 1000"})
    void table(int days, long expected) {
        assertThat(fee.of(days)).isEqualTo(expected);
    }
}
```

## Mockito

```java
@ExtendWith(MockitoExtension.class)
class ServiceTest {
    @Mock Repo repo;
    @Captor ArgumentCaptor<Item> saved;
    Service service;

    @BeforeEach void setUp() { service = new Service(repo, Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC)); }

    @Test void example() {
        when(repo.find(1L)).thenReturn(Optional.of(item));
        when(repo.save(any())).thenAnswer(call -> call.getArgument(0));

        service.doIt(1L);

        verify(repo).save(saved.capture());
        assertThat(saved.getValue().status()).isEqualTo(DONE);
        verify(mailer, never()).send(any());
        verifyNoInteractions(audit);
    }
}
```

## @WebMvcTest

```java
@WebMvcTest(BookController.class)
class BookControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean BookService service;

    @Test void get() throws Exception {
        when(service.find(1)).thenReturn(Optional.of(new BookDto(1, "Dune", "Herbert")));
        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));
    }
}
```

## @DataJpaTest + Testcontainers

```kotlin
testImplementation("org.springframework.boot:spring-boot-testcontainers")
testImplementation("org.testcontainers:junit-jupiter")
testImplementation("org.testcontainers:postgresql")
```

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class RepoTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
}
```

## Какой тест писать

| Что проверить | Тест |
|---|---|
| расчёт, правило | unit |
| сервис и его побочные эффекты | unit + Mockito |
| адреса, коды, JSON, ошибки HTTP | `@WebMvcTest` |
| запросы и ограничения базы | `@DataJpaTest` + Testcontainers |
| сценарий целиком | `@SpringBootTest` + Testcontainers |
