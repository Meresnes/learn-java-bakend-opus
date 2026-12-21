# Урок 1. От URL до ответа в Tomcat

## Как проходить урок

Открой [Products.java](../exercises/src/main/java/course/ch17/Products.java) и [ProductsTest.java](../exercises/src/test/java/course/ch17/ProductsTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest"
~~~

В главе 07 Spring MVC связывал метод контроллера с запросом. Здесь контракт описывает JAX-RS, а выполняет его Apache CXF. Открой [web.xml](../src/main/webapp/WEB-INF/web.xml). Контейнер получает WAR, монтирует servlet на /api/*, CXF ищет ресурс, Jackson преобразует тело. Тесты поднимают реальный Tomcat 9 на свободном порту и отправляют запросы в собранный архив.

~~~text
/catalog   /api      /products    /A     ?copies=2
   WAR      servlet   класс        метод   параметр
~~~

В тесте архив смонтирован в корень, поэтому префикса /catalog нет. Упражнения по порядку дополняют один ресурс. Посмотри на аннотации над методами до написания кода.

---

## Шаг 1. Идентификатор запроса

### Теория

#### Что делает фильтр

ContainerRequestFilter работает до обработки запроса, ContainerResponseFilter получает запрос и уже подготовленный ответ. Подобно middleware в Express, один фильтр обслуживает несколько маршрутов. В этой задаче он переносит метку запроса в ответ.

~~~java
package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.container.*;
import java.net.http.*;
import java.util.Map;

public class Demo {
    public static void main(String[] args) throws Exception {
        var h = new javax.ws.rs.core.MultivaluedHashMap<String, String>();
        h.add("Lang", "ru");
        h.putSingle("Lang", "en");
        System.out.println(h.getFirst("Lang"));
    }
}
~~~

**Вывод**

~~~text
en
~~~

Регистрация провайдера указана в jaxrs.providers. putSingle заменяет список значений ключа. add дописывает ещё одно. Метка нужна для сопоставления логов и не подтверждает личность клиента.

#### Коротко

Общее для всех ответов поведение удобно вынести в фильтр.

### Задание

В `Products.java` найди `// ШАГ 1` и метод `trace`. Верни очищенный от крайних пробелов идентификатор X-Trace. Если значения нет или оно пустое, верни local.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| пробелы | local |
| r7 | r7 |

### Проверка

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest.step01*"
~~~

---

## Шаг 2. Параметры GET

### Теория

#### Кто разбирает адрес

@Path на классе задаёт префикс. @GET выбирает HTTP-метод. @PathParam берёт сегмент адреса, @QueryParam читает строку запроса. Это аналоги @PathVariable и @RequestParam из Spring MVC.

~~~java
package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.container.*;
import java.net.URI;
import java.net.http.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        URI u = URI.create("/seats/7?row=3");
        System.out.println(u.getPath());
        System.out.println(u.getQuery());
    }
}
~~~

**Вывод**

~~~text
/seats/7
row=3
~~~

CXF преобразует строку в int до входа в метод. @DefaultValue работает при отсутствии параметра. Для текста вместо числа ошибка может возникнуть ещё до бизнес-проверки. В примере URI разбирается без сервера.

#### Коротко

Путь идентифицирует ресурс, query уточняет операцию.

### Задание

В `Products.java` найди `// ШАГ 2` и метод `get`. Верни JSON с полями code и copies. Число копий по умолчанию равно 1. Для числа меньше единицы выброси Invalid с полем copies.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| GET /A?copies=2 | code=A, copies=2 |
| GET /B | copies=1 |

### Проверка

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest.step02*"
~~~

---

## Шаг 3. Входная модель и конвертер

### Теория

#### Контракт по обе стороны HTTP

RO в этом курсе означает объект REST-контракта. У запроса есть поля для Jackson. После проверки сервису можно передать отдельное значение с явно заданными инвариантами. В TS это напоминает переход от данных формы к аргументам функции.

~~~java
package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.container.*;
import java.net.http.*;
import java.util.Map;

public class Demo {
    public static void main(String[] args) throws Exception {
        String raw = "  MSK ";
        var city = Map.of("airport", raw.strip());
        System.out.println(city.get("airport"));
    }
}
~~~

**Вывод**

~~~text
MSK
~~~

Конвертер удобно тестировать без Tomcat. При добавлении служебных полей на сервере явно выбери, какие из них разрешено выводить в JSON.

#### Коротко

Изменения формы входа можно локализовать в конвертере.

### Задание

В `Products.java` найди `// ШАГ 3` и метод `convert`. Преобразуй Input в новый Item без крайних пробелов. Не меняй вход. При отсутствии тела или кода выброси Invalid(code), при пустом названии Invalid(name). Пробелы не считаются значением.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| X и Milk | Item(X, Milk) |
| пустое имя | Invalid(name) |

### Проверка

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest.step03*"
~~~

---

## Шаг 4. Ответ POST

### Теория

#### Согласование формата

@Consumes задаёт допустимый Content-Type запроса. @Produces ограничивает формат ответа с учётом Accept. Неподдерживаемый тип входа обычно даёт 415, несовместимый Accept — 406. Аналог ResponseEntity здесь называется Response.

~~~java
package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.container.*;
import java.net.http.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Response r = Response.accepted("queued").build();
        System.out.println(r.getStatus());
    }
}
~~~

**Вывод**

~~~text
202
~~~

Response.status создаёт builder. entity принимает объект, а build завершает сборку. Сериализацию выполнит JacksonJsonProvider. Ручная сборка JSON может испортить кавычки в названии.

#### Коротко

Описание формата и сериализация выполняют разные роли.

### Задание

В `Products.java` найди `// ШАГ 4` и метод `create`. Верни 201 и преобразованную карточку товара. Сохранение в БД в этом уроке не требуется. Ошибку конвертации передай наружу.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| валидный JSON | 201 и Item |
| пустой code | Invalid(code) |

### Проверка

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest.step04*"
~~~

---

## Шаг 5. Ошибки полей

### Теория

#### ExceptionMapper и граница API

ExceptionMapper<E> преобразует ошибку определённого типа в Response. В Spring MVC похожую задачу выполнял @ExceptionHandler. Вложенный класс Errors зарегистрирован через имя с символом $ в web.xml.

~~~java
package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.container.*;
import javax.ws.rs.ext.ExceptionMapper;
import java.net.http.*;
import java.util.Map;

public class Demo {
    public static void main(String[] args) throws Exception {
        ExceptionMapper<IllegalStateException> conflict =
                e -> Response.status(409).build();
        System.out.println(conflict.toResponse(new IllegalStateException()).getStatus());
    }
}
~~~

**Вывод**

~~~text
409
~~~

Не превращай все исключения в 400. Ошибка соединения с базой имеет другую причину. Клиенту удобно сопоставить field с именем input в React. Внутренние сообщения БД оставь в серверном логе.

#### Коротко

Выбирай тип ошибки, на которую клиент способен отреагировать.

### Задание

В `Products.java` найди `// ШАГ 5` и метод `problem`. Преобразуй Invalid в ответ 400 c единственным JSON-полем field, содержащим имя проблемного параметра.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| Invalid(code) | 400, field=code |
| Invalid(copies) | 400, field=copies |

### Проверка

~~~bash
./gradlew :ch17-jaxrs-cxf:test --tests "*ProductsTest.step05*"
~~~

## Что запомнить

- Общее для всех ответов поведение удобно вынести в фильтр.
- Путь идентифицирует ресурс, query уточняет операцию.
- Изменения формы входа можно локализовать в конвертере.
- Описание формата и сериализация выполняют разные роли.
- Выбирай тип ошибки, на которую клиент способен отреагировать.

## Почитать глубже

- [Apache CXF — JAX-RS](https://cxf.apache.org/docs/jax-rs.html)
- [Tomcat 9 — развёртывание](https://tomcat.apache.org/tomcat-9.0-doc/deployer-howto.html)
