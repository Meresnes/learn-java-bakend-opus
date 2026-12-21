# Глава 17. JAX-RS, Apache CXF и Tomcat

**Время** ~3–5 часов · **Модуль Gradle** `:ch17-jaxrs-cxf`

## Цели главы

Собери небольшой HTTP API для карточки товара. Разбери, как CXF выбирает метод, кто читает JSON и как вернуть ошибку прямо под полем формы.

## Уроки

### 1. [От URL до ответа в Tomcat](theory/01-resource.md)

1. Идентификатор запроса
2. Параметры GET
3. Входная модель и конвертер
4. Ответ POST
5. Ошибки полей

## Как заниматься

Используй JDK 21. Компилятор проверит совместимость с Java 11. Иди по порядку, следующие шаги могут зависеть от предыдущих. Пиши в `exercises/src/main`, тесты находятся в `exercises/src/test`. Примеры Demo из теории можно запускать по одному в тестовом пакете course.ch17. Команды выполняй из корня курса.

~~~bash
# Все 5 шагов на твоём коде
./gradlew :ch17-jaxrs-cxf:test

# Те же проверки на эталоне
./gradlew :ch17-jaxrs-cxf:test -Psolutions
~~~

## Сборка WAR и запуск в Tomcat 9

Сравни [web.gradle](web.gradle) с [build.gradle.kts](build.gradle.kts). Groovy позволяет опустить скобки в `apply plugin: 'war'`. Блок `war { ... }` настраивает задачу по имени, а Kotlin DSL подключает скрипт через `apply(from = "web.gradle")`. Архив содержит WEB-INF/classes, зависимости в WEB-INF/lib и web.xml. Servlet API предоставляет Tomcat, поэтому зависимость помечена compileOnly.

~~~powershell
.\gradlew.bat :ch17-jaxrs-cxf:war -Psolutions
$war = (Resolve-Path chapters/17-jaxrs-cxf/build/libs/catalog.war).Path
docker run --rm -p 127.0.0.1:8087:8080 -v "${war}:/usr/local/tomcat/webapps/catalog.war:ro" tomcat:9-jdk21-temurin
~~~

Во втором терминале выполни `curl.exe -i "http://localhost:8087/catalog/api/products/A?copies=2"`. Ожидай 200 и JSON. Для своего решения убери -Psolutions и перезапусти контейнер после сборки. Тесты используют встроенный Tomcat без Docker.

[Шпаргалка](cheatsheet.md) · [Прогресс](../../PROGRESS.md)

## Вопросы для самопроверки

1. Кто связывает URL с Java-методом?
   <details><summary>Ответ</summary>CXF читает аннотации JAX-RS у зарегистрированных ресурсов.</details>

2. Почему возможен ответ 415?
   <details><summary>Ответ</summary>Content-Type запроса не поддерживается ресурсом.</details>

3. Как клиент выбирает формат ответа?
   <details><summary>Ответ</summary>Через заголовок Accept.</details>

4. Где выставить заголовок сразу для разных методов?
   <details><summary>Ответ</summary>В зарегистрированном фильтре ответов.</details>

5. Почему при запуске в Tomcat появляется дополнительный сегмент пути?
   <details><summary>Ответ</summary>При стандартном развёртывании имя WAR определяет путь контекста.</details>
