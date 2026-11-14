# Шпаргалка · Глава 04

## Подключение (build.gradle.kts)

```kotlin
implementation(platform("com.fasterxml.jackson:jackson-bom:2.19.2"))
implementation("com.fasterxml.jackson.core:jackson-databind")              // JSON
implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")  // XML
implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")   // java.time
```

## Мапперы

```java
ObjectMapper json = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

XmlMapper xml = XmlMapper.builder()
        .addModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .enable(SerializationFeature.INDENT_OUTPUT)
        .configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true)
        .build();
```

Маппер создаётся один раз и хранится в `static final` поле.

## Чтение и запись

```java
String text = mapper.writeValueAsString(obj);
Book book = mapper.readValue(text, Book.class);
List<Book> books = mapper.readValue(text, new TypeReference<List<Book>>() { });
JsonNode root = mapper.readTree(text);
root.path("meta").path("version").asText();      // isMissingNode(), isNull()
```

## Ошибки

```java
try {
    return mapper.readValue(text, Book.class);
} catch (JsonProcessingException e) {
    throw new DataFormatException("Cannot read book", e);
}
```

## Аннотации для обоих форматов

```java
@JsonProperty("full_name")                            // имя
@JsonIgnore                                           // не писать и не читать
@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)   // только принимать
@JsonInclude(JsonInclude.Include.NON_NULL)            // перед классом: без пустых полей
@JsonFormat(pattern = "dd.MM.yyyy")                   // формат даты (MM — месяц, mm — минуты)
@JsonIgnoreProperties(ignoreUnknown = true)           // перед классом: пропускать незнакомое
@JsonValue / @JsonCreator                             // значение enum
@JsonSerialize(using = X.class) / @JsonDeserialize(using = Y.class)
```

## Аннотации только для XML

```java
@JacksonXmlRootElement(localName = "catalog")         // перед классом: имя корня
@JacksonXmlProperty(isAttribute = true)               // атрибут
@JacksonXmlProperty(localName = "price-cents")        // имя элемента
@JacksonXmlText                                       // текст элемента

@JacksonXmlElementWrapper(localName = "books")        // <books><book/><book/></books>
@JacksonXmlProperty(localName = "book")
private List<BookXml> books = new ArrayList<>();

@JacksonXmlElementWrapper(useWrapping = false)        // <tag/><tag/> без обёртки
@JacksonXmlProperty(localName = "tag")
private List<String> tags = new ArrayList<>();
```

## Модель для XML

```java
public class BookXml {
    private String id;
    public BookXml() { }                               // конструктор без параметров
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
```

## Свои сериализаторы

```java
public class MoneySerializer extends JsonSerializer<Long> {
    @Override
    public void serialize(Long cents, JsonGenerator gen, SerializerProvider sp) throws IOException {
        gen.writeString(BigDecimal.valueOf(cents, 2).toPlainString());
    }
}

public class MoneyDeserializer extends JsonDeserializer<Long> {
    @Override
    public Long deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        return new BigDecimal(p.getText()).movePointRight(2).longValueExact();
    }
}
```

## Ловушки

| Ловушка | Правильно |
|---|---|
| `readValue(json, List.class)` | `TypeReference<List<Book>>` |
| `LocalDate` без модуля | `JavaTimeModule` |
| дата массивом `[2026,1,5]` | `disable(WRITE_DATES_AS_TIMESTAMPS)` |
| падение на новом поле | `FAIL_ON_UNKNOWN_PROPERTIES` или `@JsonIgnoreProperties` |
| `mm` вместо `MM` в шаблоне даты | `MM` — месяц |
| record для XML со списком в обёртке | обычный класс (POJO) |
| `node.get("x").get("y")` → NPE | `node.path("x").path("y")` |
| деньги через `double` | `BigDecimal` |
