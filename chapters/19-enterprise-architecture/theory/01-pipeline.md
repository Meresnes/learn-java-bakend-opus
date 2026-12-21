# Урок 1. Путь карточки по цепочке обработки

## Как проходить урок

Открой [Pipeline.java](../exercises/src/main/java/course/ch19/Pipeline.java) и [PipelineTest.java](../exercises/src/test/java/course/ch19/PipelineTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest"
~~~

В главе 09 контроллер вызывал сервис напрямую. Теперь в одном сценарии участвуют несколько заменяемых этапов. Проследи, где меняется тип данных и кто вправе вызвать хранилище.

~~~text
HTTP          сервис                         хранилище
RequestRO → Context → Validate → Persist → ProductPO → Dao
               ↓                              ↓
ResponseRO ← ResultDTO ←──────────────────── id
~~~

В одном файле собраны маленькие типы, чтобы можно было поставить точки останова во всех переходах. В многомодульной сборке вынеси контракты в api, реализацию и DAO в service, адаптер HTTP в rest. Зависимости service → api и rest → api позволяют менять реализацию без прямого вызова DAO из REST. Конкретную реализацию выбирает конфигурация приложения.

---

## Шаг 1. Граница REST

### Теория

#### Данные вызова

RO описывает HTTP-контракт. Context переносит вход и промежуточный результат одной операции между исполнителями. В отличие от React Context это обычный объект Java, который явно передаётся по цепочке.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var form = new HashMap<String, String>();
        form.put("city", "Рим");
        var snapshot = Map.copyOf(form);
        form.clear();
        System.out.println(snapshot.get("city"));
    }
}
~~~

**Вывод**

~~~text
Рим
~~~

Один изменяемый контекст на все запросы приведёт к смешению результатов. Создавай его заново. Контекст не должен хранить зависимости приложения вроде соединения с БД.

#### Коротко

У каждого вызова свой объект данных.

### Задание

В `Pipeline.java` найди `// ШАГ 1` и метод `context`. Создай контекст запроса с очищенным кодом и исходным остатком. Для null вместо кода подставь пустую строку. Не меняй вход.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| пробелы вокруг A | A |
| null | пустая строка |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step01*"
~~~

---

## Шаг 2. Команда проверки

### Теория

#### Command

Паттерн Command представляет действие объектом. Его можно создать сейчас и выполнить позднее. Интерфейс с одним абстрактным методом удобно реализовать лямбдой. Сравни передачу обработчика onClick и его немедленный вызов в React.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Consumer<Integer> check = n -> {
            if (n < 1) throw new IllegalArgumentException("seat");
        };
        check.accept(2);
        System.out.println("OK");
    }
}
~~~

**Вывод**

~~~text
OK
~~~

Executor в уроке означает исполнителя бизнес-операции. Он работает в обычном стеке вызовов. Ошибка проверки передаётся вызывающему коду исключением.

#### Коротко

Создание команды и её выполнение разделены.

### Задание

В `Pipeline.java` найди `// ШАГ 2` и метод `validate`. Верни этап проверки. Пустой или пробельный код и отрицательный остаток отклоняй через IllegalArgumentException с именем поля. Результат не заполняй.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| пустой код | code |
| stock=-1 | stock |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step02*"
~~~

---

## Шаг 3. Адаптация для DAO

### Теория

#### PO и DTO

Persistence Object отражает поля хранилища. DTO передаёт результат сервиса клиенту внутри приложения. В главе 16 RowMapper преобразовывал строку БД в объект. Здесь движемся в обратном направлении.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        ToLongFunction<String> insert = key -> 42L;
        long id = insert.applyAsLong("seat");
        System.out.println(id);
    }
}
~~~

**Вывод**

~~~text
42
~~~

Зависимость от интерфейса Dao позволяет передать в тест лямбду и посчитать реальные вызовы. Хранилище может смениться, а код проверки останется прежним.

#### Коротко

DAO получает модель хранения, вызывающая сторона получает результат операции.

### Задание

В `Pipeline.java` найди `// ШАГ 3` и метод `persist`. Верни исполнителя записи. При выполнении передай DAO один ProductPO и положи полученный id в результат контекста.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A и 2 | sku=A, quantity=2 |
| DAO вернул 17 | result.id=17 |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step03*"
~~~

---

## Шаг 4. Составной этап

### Теория

#### Composite и Chain of Responsibility

Composite даёт общей группе тот же интерфейс, что и у отдельного элемента. В Chain of Responsibility обработчик может передать запрос дальше или завершить обработку. Здесь решение о продолжении принимает цикл, пока исполнители завершаются успешно.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Consumer<String> first = s -> System.out.println("read");
        Consumer<String> last = System.out::println;
        first.andThen(last).accept("done");
    }
}
~~~

**Вывод**

~~~text
read
done
~~~

Это вариант конвейера с остановкой при ошибке. Если обработчик сам поймает исключение и промолчит, цепочка продолжит работу. Не путай остановку цепочки с откатом уже сделанных записей.

#### Коротко

Порядок и условие продолжения являются частью контракта.

### Задание

В `Pipeline.java` найди `// ШАГ 4` и метод `group`. Собери группу с неизменным порядком на момент сборки. Передавай один контекст всем этапам. При первой ошибке прерви работу и пробрось её.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| 1, ошибка, 3 | выполнен 1, затем ошибка |
| пустая группа | нет действий |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step04*"
~~~

---

## Шаг 5. Наблюдатели и декоратор

### Теория

#### Decorator и Observer

Декоратор реализует тот же интерфейс и добавляет поведение вокруг делегата. Наблюдатели подписываются на результат, не меняя код записи. В главе 15 похожую роль выполняли прокси и слушатели Spring.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        List<Consumer<String>> listeners = List.of(System.out::println);
        Runnable task = () -> listeners.forEach(l -> l.accept("ready"));
        task.run();
    }
}
~~~

**Вывод**

~~~text
ready
~~~

Список здесь обходится синхронно. Если слушатель бросит исключение, остальные не получат событие. Для согласования с реальной БД важно дождаться commit. В проекте для этого появится отдельный журнал событий.

#### Коротко

Декоратор расширяет действие, наблюдатели реагируют на результат.

### Задание

В `Pipeline.java` найди `// ШАГ 5` и метод `observed`. Оберни исполнителя. После успешного завершения при наличии результата передай его каждому подписчику по порядку. Ошибку делегата передай без оповещения.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| успех и 2 слушателя | 2 уведомления |
| сбой | 0 уведомлений |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step05*"
~~~

---

## Шаг 6. Сборка сегментов

### Теория

#### Кто определяет маршрут

Segment называет часть процесса. Executor реализует действие, а Pipeline задаёт последовательность. В большом приложении порядок часто определяется отдельной регистрацией. Поиск только по имени метода сохранения может пропустить такую связь.

~~~java
package course.ch19;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Map<String, Runnable> actions = Map.of("PRINT", () -> System.out.println("ticket"));
        actions.get("PRINT").run();
    }
}
~~~

**Вывод**

~~~text
ticket
~~~

Начни с места сборки. Найди ключ сегмента, зарегистрированный объект и вызов его метода. Проверь отрицательный сценарий отдельно. Даже при выброшенной ошибке запись могла произойти слишком рано.

#### Коротко

Состав и порядок операций проверяй вместе.

### Задание

В `Pipeline.java` найди `// ШАГ 6` и метод `save`. Собери CHECK перед WRITE с исполнителями предыдущих шагов. Верни ResponseRO с ключом P-id. При ошибке проверки не вызывай DAO.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| stock=-1 | ноль записей |
| id=42 | P-42 |

### Проверка

~~~bash
./gradlew :ch19-enterprise-architecture:test --tests "*PipelineTest.step06*"
~~~

## Что запомнить

- У каждого вызова свой объект данных.
- Создание команды и её выполнение разделены.
- DAO получает модель хранения, вызывающая сторона получает результат операции.
- Порядок и условие продолжения являются частью контракта.
- Декоратор расширяет действие, наблюдатели реагируют на результат.
- Состав и порядок операций проверяй вместе.

## Почитать глубже

- [Spring — контейнер и события](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/core.html)
