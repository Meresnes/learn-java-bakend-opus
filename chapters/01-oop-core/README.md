# Глава 01. ООП, records, enums, sealed, исключения

**Время:** ~8–10 часов · **Модуль Gradle:** `:ch01-oop-core`

## Цели главы

- Писать классы, которые сами защищают своё состояние (инкапсуляция, валидация, fail-fast).
- Понимать, когда нужен интерфейс, абстрактный класс или композиция.
- Правильно реализовывать `equals`/`hashCode`/`toString` и использовать `record` для value-объектов и DTO.
- Моделировать статусы и варианты через `enum` и `sealed` + pattern matching.
- Проектировать иерархию исключений и не допускать утечек ресурсов.

Сквозной домен главы — **библиотека**: книги, читатели, выдачи, штрафы. Тот же домен будет в итоговом проекте.

## Уроки

| # | Урок (теория и задания по шагам) | Файлы с кодом | Тесты |
|---|---|---|---|
| 1 | [Классы и инкапсуляция](theory/01-classes-encapsulation.md) | [`classes/BankAccount`](exercises/src/main/java/course/ch01/classes/BankAccount.java) | `BankAccountTest` |
| 2 | [Наследование, интерфейсы, композиция](theory/02-inheritance-interfaces.md) | [`inheritance/*`](exercises/src/main/java/course/ch01/inheritance/) | `InheritanceTest` |
| 3 | [equals/hashCode, records, неизменяемость](theory/03-equals-records-immutability.md) | [`objects/*`](exercises/src/main/java/course/ch01/objects/) | `ObjectsTest` |
| 4 | [enum, sealed, pattern matching](theory/04-enums-sealed.md) | [`enums/*`](exercises/src/main/java/course/ch01/enums/) | `EnumsTest` |
| 5 | [Исключения и try-with-resources](theory/05-exceptions.md) | [`exceptions/*`](exercises/src/main/java/course/ch01/exceptions/) | `ExceptionsTest` |

Готовый вспомогательный код (его не нужно менять) лежит в [`shared/`](shared/src/main/java/course/ch01/).

```bash
./gradlew :ch01-oop-core:test
./gradlew :ch01-oop-core:test --tests "*InheritanceTest" # один урок
./gradlew :ch01-oop-core:test -Psolutions                # эталон
```

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Почему `equals(Member other)` не работает в `HashSet`, хотя логика внутри верная?
   <details><summary>Ответ</summary>Это перегрузка, а не переопределение: коллекции вызывают <code>equals(Object)</code>. Аннотация <code>@Override</code> сразу показала бы ошибку компиляции. Кроме того, без <code>hashCode</code> <code>HashSet</code> положит «равные» объекты в разные корзины.</details>
2. Чем `IllegalArgumentException` отличается от `IllegalStateException`?
   <details><summary>Ответ</summary>IAE — плох сам аргумент (<code>deposit(-5)</code>). ISE — аргумент нормальный, но состояние объекта не позволяет операцию (снять 100 при балансе 50).</details>
3. Когда выбрать `record`, а когда обычный класс?
   <details><summary>Ответ</summary><code>record</code> — неизменяемые данные: DTO, value-объекты, события, ключи Map. Класс — изменяемое состояние (<code>BankAccount</code>), сервисы, JPA-сущности (Hibernate нужен конструктор без аргументов и изменяемые поля).</details>
4. Что даёт `sealed interface` по сравнению с обычным интерфейсом?
   <details><summary>Ответ</summary>Закрытый список наследников. Компилятор проверяет полноту <code>switch</code> без <code>default</code>: при добавлении нового типа все необработанные места перестанут компилироваться.</details>
5. Почему бизнес-исключения обычно наследуют `RuntimeException`, а не `Exception`?
   <details><summary>Ответ</summary>Checked-исключения заставляют писать <code>throws</code> по всей цепочке вызовов (контроллер → сервис → репозиторий), хотя обрабатываются они обычно в одном месте, в глобальном обработчике. Spring тоже построен на unchecked-исключениях.</details>
6. Что не так с `catch (Exception e) {}`?
   <details><summary>Ответ</summary>Ошибка «проглатывается»: нет ни лога, ни реакции, а программа продолжает работу в некорректном состоянии. Лови конкретный тип и либо обрабатывай осмысленно, либо оборачивай с cause и пробрасывай дальше.</details>
