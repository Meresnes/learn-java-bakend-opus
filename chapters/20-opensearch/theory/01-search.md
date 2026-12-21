# Урок 1. Поиск и восстановление индекса

## Как проходить урок

Открой [Search.java](../exercises/src/main/java/course/ch20/Search.java) и [SearchTest.java](../exercises/src/test/java/course/ch20/SearchTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest"
~~~

Запусти Docker Desktop. Тесты поднимают временный OpenSearch 2.14 и PostgreSQL 16. Первый запуск может занять несколько минут. В [SearchHttp](../shared/src/main/java/course/ch20/SearchHttp.java) уже есть транспорт. Метод call принимает HTTP-метод, относительный путь без начального слеша и тело. Map превращается в JSON, строка отправляется как есть. В примерах разбираем форму JSON локально, в упражнениях запрос действительно уходит в OpenSearch.

| Источник | Наблюдение |
|---|---|
| product в PostgreSQL | актуальные данные |
| документ по _id | последняя принятая индексом версия |
| _search | версия после refresh |

В тестах имя индекса уникально. Записывай документы с _id, равным коду, и делай их видимыми к возврату метода. Все коды в этом уроке буквенно-цифровые.

---

## Шаг 1. Явный mapping

### Теория

#### Как устроен индекс

Индекс хранит документы JSON. Mapping задаёт типы и правила индексации. PUT /имя принимает объект mappings, внутри properties каждое имя указывает на описание с type. Инвертированный индекс связывает термы с документами.

~~~java
package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var field = Map.of("type", "date");
        System.out.println(new ObjectMapper().writeValueAsString(field));
    }
}
~~~

**Вывод**

~~~text
{"type":"date"}
~~~

Анализатор text разбивает текст на токены. Стандартный анализатор приводит слова к нижнему регистру. У keyword полное значение сохраняется одним термом. Изменение типа существующего поля обычно требует нового индекса.

#### Коротко

Для поиска по словам и для фильтра по коду нужны разные типы.

### Задание

В `Search.java` найди `// ШАГ 1` и метод `create`. Создай индекс с полями code и category для точных совпадений, name для полнотекстового поиска и stock для целых чисел.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| code, category | keyword |
| name | text |
| stock | integer |

### Проверка

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest.step01*"
~~~

---

## Шаг 2. Пакетная запись

### Теория

#### Формат NDJSON

POST /индекс/_bulk получает строки, разделённые переводом строки. Для действия index первая строка имеет вид {"index":{"_id":"7"}}, следующая содержит документ целиком. В конце последней строки обязателен перевод строки.

~~~java
package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var json = new ObjectMapper();
        String row = json.writeValueAsString(Map.of("city","Омск")) + "\n";
        System.out.println(row.endsWith("\n"));
    }
}
~~~

**Вывод**

~~~text
true
~~~

JSON-массив не заменяет NDJSON. Ответ содержит общий флаг errors и результаты items. Параметр refresh=true ускоряет видимость для теста, но частые принудительные обновления снижают производительность массовой загрузки.

#### Коротко

Стабильный _id делает повтор записи предсказуемым.

### Задание

В `Search.java` найди `// ШАГ 2` и метод `bulk`. Передай товары одной пакетной командой. Повтор кода обновляет документ. На пустом списке ничего не делай. При частичной ошибке выброси IllegalStateException.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A,B,A | 2 документа |
| stock=oops | ошибка |

### Проверка

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest.step02*"
~~~

---

## Шаг 3. Поиск и страницы

### Теория

#### Запрос как дерево

POST /индекс/_search принимает query. Внутри bool условие must с match анализирует поисковый текст, filter с term проверяет точный терм. Пример условия — {"term":{"city":"Рим"}}. На верхнем уровне from и size задают окно, sort — массив объектов вида {"price":"asc"}.

~~~java
package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var json = new ObjectMapper().readTree("{\"rows\":[{\"id\":7}]}");
        System.out.println(json.at("/rows/0/id").asInt());
    }
}
~~~

**Вывод**

~~~text
7
~~~

Ответ содержит hits.hits, каждый элемент включает _id и _source. В Jackson путь at работает по JSON Pointer. Как и в SQL, для стабильных страниц нужен дополнительный уникальный ключ сортировки.

#### Коротко

В поиске различай анализируемый текст и точные фильтры.

### Задание

В `Search.java` найди `// ШАГ 3` и метод `find`. Верни коды со словом в названии и точной категорией. Сортируй по убыванию остатка, при равенстве по возрастанию кода. offset задаёт число пропускаемых строк.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| TEA, hot, 0, 1 | B |
| tea, hot, 1, 2 | A |

### Проверка

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest.step03*"
~~~

---

## Шаг 4. Агрегации

### Теория

#### Группы и счётчики

Аналог GROUP BY здесь называется terms aggregation. В запросе aggs содержит именованную группу, внутри неё terms с полем field и лимитом size. Верхнее size=0 отключает выдачу документов, сохраняя подсчёты.

~~~java
package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var bucket = Map.of("key","EU","doc_count",3);
        System.out.println(bucket.get("doc_count"));
    }
}
~~~

**Вывод**

~~~text
3
~~~

Читай aggregations → имя → buckets. В каждом блоке key обозначает группу, doc_count — количество. При большом числе уникальных значений результат может быть усечён. Для полного перебора используют composite aggregation.

#### Коротко

Агрегация считает группы на стороне поисковой системы.

### Задание

В `Search.java` найди `// ШАГ 4` и метод `totals`. Получить число товаров по каждой категории средствами OpenSearch. В справочнике до 100 категорий.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| hot,hot,cold | hot=2, cold=1 |
| пустой индекс | пустая карта |

### Проверка

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest.step04*"
~~~

---

## Шаг 5. Восстановление из PostgreSQL

### Теория

#### Почему refresh не исправляет старые данные

Если в таблице уже Coffee, а в _source всё ещё Tea, до индекса не дошла запись. Refresh покажет только принятые изменения. _reindex копирует документы между индексами, поэтому не восстановит пропущенные изменения базы.

~~~java
package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var expected = Set.of("x", "y");
        var missing = new HashSet<>(expected);
        missing.remove("x");
        System.out.println(missing);
    }
}
~~~

**Вывод**

~~~text
[y]
~~~

Создай новый индекс, заполни его из источника истины, сравни число и содержимое документов. В рабочем приложении переключают alias и учитывают изменения за время копирования. Для большой таблицы загружай порциями.

#### Коротко

Сначала проверь источник расхождения, затем выбирай способ восстановления.

### Задание

В `Search.java` найди `// ШАГ 5` и метод `rebuild`. Заново создай проекцию небольшой таблицы product(code,name,category,stock) в новом пустом индексе. Сохрани прежний индекс и оставь переданное соединение открытым.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| устаревший поиск Tea | A |
| после восстановления Tea | B |

### Проверка

~~~bash
./gradlew :ch20-opensearch:test --tests "*SearchTest.step05*"
~~~

## Что запомнить

- Для поиска по словам и для фильтра по коду нужны разные типы.
- Стабильный _id делает повтор записи предсказуемым.
- В поиске различай анализируемый текст и точные фильтры.
- Агрегация считает группы на стороне поисковой системы.
- Сначала проверь источник расхождения, затем выбирай способ восстановления.

## Почитать глубже

- [OpenSearch — руководство](https://docs.opensearch.org/)
- [Testcontainers](https://java.testcontainers.org/)
