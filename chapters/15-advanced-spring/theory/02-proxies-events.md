# Урок 2. Прокси, внутренние вызовы и события

## Как проходить урок

Открой [Audit.java](../exercises/src/main/java/course/ch15/Audit.java) и [AuditTest.java](../exercises/src/test/java/course/ch15/AuditTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest"
~~~

При сохранении карточки нужно записать факт вызова и оповестить витрину об успехе. Аудит оборачивает вызов, витрина реагирует на отдельное событие. В шагах 1–3 создадим Spring AOP прокси явно, чтобы видеть его границы. В шагах 4–5 подключим настоящий контейнер.

Внимательно посмотри на готовый Store. Метод saveAll вызывает save у того же экземпляра. Перед шагом 3 попробуй предсказать число записей в журнале.

## Как читать трассу вызова

~~~text
клиент → Writer (прокси) → перехватчик → Store.saveAll
                                              ↓
                                         this.save
~~~

Поставь точку останова в `Store.save`. Запусти шаг 3 и посмотри на ближайший вызов в стеке. Затем сравни его с прямым вызовом `proxy.save("A")`. На входе в метод код товара одинаковый, но путь до метода отличается.

В терминах AOP точку, где можно вмешаться в выполнение, называют *join point*. В Spring AOP это выполнение метода. Правило отбора вызовов называется *pointcut*. В этом упражнении совет применяется ко всем методам бизнес-интерфейса.

---

## Шаг 1. Граница вызова

### Теория

#### Что перехватывает Spring AOP

Прокси реализует контракт сервиса и передаёт вызов целевому объекту. Advice задаёт дополнительное поведение. Как middleware в Express, перехватчик решает, когда передать управление дальше. В Spring MethodInterceptor получает объект вызова с методом, аргументами и proceed().

~~~java
import org.springframework.aop.framework.ProxyFactory;
import org.aopalliance.intercept.MethodInterceptor;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Runnable job = () -> System.out.println("run");
        ProxyFactory f = new ProxyFactory(job);
        f.addAdvice((MethodInterceptor) call -> {
            System.out.println("before");
            return call.proceed();
        });
        ((Runnable) f.getProxy()).run();
    }
}
~~~

**Вывод**

~~~text
before
run
~~~

ProxyFactory(target) обнаруживает интерфейсы. JDK-прокси приводят к интерфейсу. Прокси на основе подкласса (CGLIB) не может переопределить final или private метод. В приложении эту сборку часто выполняет инфраструктура Spring автоматически.

#### Коротко

Совет срабатывает на вызове, который прошёл через прокси.

### Задание

В `Audit.java` найди `// ШАГ 1` и метод `wrap`. Верни Spring-прокси над переданным Writer с заданным перехватчиком. Исходный объект должен остаться доступным отдельно.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| proxy.save(A) | ok:A и один перехват |
| target.save(A) | без перехвата |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest.step01*"
~~~

---

## Шаг 2. Журнал при исключении

### Теория

#### Жизненный цикл вызова

Around advice охватывает участок до и после proceed(). Продолжение может вызвать следующий перехватчик или сам сервис. Без proceed() реальная операция пропускается, двойной вызов может дважды изменить данные.

~~~java
import org.springframework.aop.framework.ProxyFactory;
import org.aopalliance.intercept.MethodInterceptor;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Runnable task = () -> { throw new IllegalStateException(); };
        ProxyFactory f = new ProxyFactory(task);
        f.addAdvice((MethodInterceptor) call -> {
            try { return call.proceed(); }
            finally { System.out.println("cleanup"); }
        });
        try { ((Runnable) f.getProxy()).run(); }
        catch (IllegalStateException e) { System.out.println("error"); }
    }
}
~~~

**Вывод**

~~~text
cleanup
error
~~~

finally исполняется и при нормальном возврате, и при исключении. Возврат из finally способен скрыть исходную ошибку. Для успешного события нужен участок после успешного proceed(), для освобождения ресурсов подходит finally.

#### Коротко

Не подменяй результат и исключение, когда добавляешь аудит.

### Задание

В `Audit.java` найди `// ШАГ 2` и метод `trace`. Верни перехватчик, который добавляет start:имяМетода перед вызовом и end:имяМетода при любом завершении. Сохрани результат или исходное исключение, выполни операцию ровно один раз.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| save(B) | start:save, end:save |
| save с пустым кодом | те же записи и ошибка |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest.step02*"
~~~

---

## Шаг 3. Вызов внутри объекта

### Теория

#### Почему this обходит совет

После входа в целевой объект this указывает на сам объект. При this.method() управление остаётся внутри него. Отсюда знакомая проблема с @Transactional из главы 08, если внутренний метод должен был открыть новую транзакцию.

~~~java
import org.springframework.aop.framework.ProxyFactory;
import org.aopalliance.intercept.MethodInterceptor;
import java.util.*;

public class Demo {
    static class Work implements Runnable {
        public void run() { this.step(); }
        void step() { System.out.println("done"); }
    }

    public static void main(String[] args) throws Exception {
        ProxyFactory f = new ProxyFactory(new Work());
        f.addAdvice((MethodInterceptor) call -> {
            System.out.println(call.getMethod().getName());
            return call.proceed();
        });
        ((Runnable) f.getProxy()).run();
    }
}
~~~

**Вывод**

~~~text
run
done
~~~

В примере step выполняется, но перехватчик видит только run. Вынеси координацию в вызывающий сервис и передавай ему зависимость через конструктор. Для каждого внешнего вызова снова применятся правила прокси.

#### Коротко

Внутренний вызов через this обходит Spring AOP прокси.

### Задание

В `Audit.java` найди `// ШАГ 3` и метод `batch`. Исправь пакетную запись. На каждый код должен приходиться отдельный вызов save через переданный Writer. Сохрани порядок и остановись при первой ошибке.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A,B | две пары записей для save |
| пустой список | нет вызовов |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest.step03*"
~~~

---

## Шаг 4. Подписчик витрины

### Теория

#### Событие внутри приложения

ApplicationEventPublisher принимает объект события. Spring ищет зарегистрированных слушателей. Для метода с @EventListener роль фильтра выполняет тип аргумента. Слушатель напоминает обработчик addEventListener, только подписку оформляет контейнер.

~~~java
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.event.EventListener;
import java.util.*;

public class Demo {
    static class Bell {
        @EventListener public void ring(String message) {
            System.out.println(message);
        }
    }

    public static void main(String[] args) throws Exception {
        try (var c = new AnnotationConfigApplicationContext(Bell.class)) {
            c.publishEvent(3);
            c.publishEvent("обед");
        }
    }
}
~~~

**Вывод**

~~~text
обед
~~~

Аннотация на объекте, созданном вручную вне контейнера, не подключает его к рассылке. Контекст по умолчанию вызывает обычных слушателей синхронно. Если обработчик бросит исключение, его может получить отправитель.

#### Коротко

Тип события связывает отправителя с заинтересованными слушателями.

### Задание

В `Audit.java` найди `// ШАГ 4` и метод `subscribe`. Подключи готовый Showcase к пустому контексту. Запуск выполняет тест. Витрина должна получать только события Saved.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| Saved(X) | [X] |
| строковое событие | без изменений |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest.step04*"
~~~

---

## Шаг 5. Уведомление об успехе

### Теория

#### Успешный метод и подтверждённая транзакция

Издатель знает только контракт события. Можно подключить ещё одного слушателя без правок в сервисе. В отдельном тесте роль издателя легко выполняет ссылка на метод списка.

~~~java
import org.springframework.context.ApplicationEventPublisher;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        List<Object> messages = new ArrayList<>();
        ApplicationEventPublisher bus = messages::add;
        bus.publishEvent("рейс открыт");
        System.out.println(messages);
    }
}
~~~

**Вывод**

~~~text
[рейс открыт]
~~~

Возврат из метода ещё не гарантирует commit внешней транзакции. Когда нужна реакция строго после её фиксации, в Spring применяют @TransactionalEventListener с фазой AFTER_COMMIT. Обычное локальное событие не переживёт остановку процесса. В следующей главе разберём границу транзакции.

#### Коротко

Публикуй факт успеха только после выполнения действия и учитывай границы транзакции.

### Задание

В `Audit.java` найди `// ШАГ 5` и метод `publish`. Сохрани код через Writer, верни ответ и опубликуй ровно одно событие Saved с исходным кодом только при успехе. Ошибку передай вызывающему коду.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| Y | ok:Y и Saved(Y) |
| пробел | ошибка без события |

### Проверка

~~~bash
./gradlew :ch15-advanced-spring:test --tests "*AuditTest.step05*"
~~~

## Что запомнить

- Совет срабатывает на вызове, который прошёл через прокси.
- Не подменяй результат и исключение, когда добавляешь аудит.
- Внутренний вызов через this обходит Spring AOP прокси.
- Тип события связывает отправителя с заинтересованными слушателями.
- Публикуй факт успеха только после выполнения действия и учитывай границы транзакции.

## Почитать глубже

- [Spring Framework 5.3 — контейнер, события и AOP](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/core.html)
