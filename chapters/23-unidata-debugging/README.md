# Глава 23. Практикум по отладке Unidata

**Время** ~3–5 часов · **Модуль Gradle** `:ch23-unidata-debugging`

## Цели главы

Научись находить точку входа, реализацию сервиса, исполнителей и SQL. Используй рабочий репозиторий только для чтения. Тесты запускают независимый пример без Unidata, Nexus и базы.

## Уроки

### 1. [От точки останова до SQL](theory/01-trace.md)

1. Запрос на входе
2. Навигация по стеку
3. Подготовка индекса
4. Ключ SQL
5. Потерянное обновление

## Как заниматься

Используй JDK 21. Компилятор проверит совместимость с Java 11. Иди по порядку, следующие шаги могут зависеть от предыдущих. Пиши в `exercises/src/main`, тесты находятся в `exercises/src/test`. Примеры Demo из теории можно запускать по одному в тестовом пакете course.ch23. Команды выполняй из корня курса.

~~~bash
# Все 5 шагов на твоём коде
./gradlew :ch23-unidata-debugging:test

# Те же проверки на эталоне
./gradlew :ch23-unidata-debugging:test -Psolutions
~~~

## Удалённая отладка локального Tomcat

1. Собери WAR из главы 17. В PowerShell из корня курса запусти локальный стенд. Обе публикации портов ограничены loopback компьютера. Используй только доверенную локальную Docker-сеть, не выставляй отладчик наружу.

~~~powershell
.\gradlew.bat :ch17-jaxrs-cxf:war -Psolutions
$war = (Resolve-Path chapters/17-jaxrs-cxf/build/libs/catalog.war).Path
docker run --rm -p 127.0.0.1:8087:8080 -p 127.0.0.1:5005:5005 -e "JPDA_ADDRESS=*:5005" -v "${war}:/usr/local/tomcat/webapps/catalog.war:ro" tomcat:9-jdk21-temurin catalina.sh jpda run
~~~

2. В IDEA открой Run → Edit Configurations → Remote JVM Debug. Укажи Attach, localhost, 5005 и модуль главы 17. При импорте Gradle с флагом -Psolutions выбери исходники solutions. Иначе открой [эталонный Products.java](../17-jaxrs-cxf/solutions/src/main/java/course/ch17/Products.java) и подключи корень solutions/src/main как источник для отладчика. Номера строк должны соответствовать собранному архиву.
3. Поставь точку в Products.get на первой исполняемой строке. Запусти Debug этой конфигурации. В другом терминале вызови `curl.exe -i "http://localhost:8087/catalog/api/products/A?copies=2"`.
4. Проверь code и copies. В Frames найди переход из CXF к методу ресурса. Нажми F9 и проверь HTTP 200 в терминале. Отключись от отладчика и заверши контейнер через Ctrl+C.

Если точка серая, сравни исходник с режимом сборки и проверь, что запрос попал в нужный порт. Для проверки локальной цепочки достаточно запустить DebugLabTest без Docker.

[Шпаргалка](cheatsheet.md) · [Прогресс](../../PROGRESS.md)

## Вопросы для самопроверки

1. Как перейти к реализации интерфейса?
   <details><summary>Ответ</summary>Ctrl+Alt+B или Go to Implementation.</details>

2. Почему поиск по имени Java-класса пропускает конфигурацию?
   <details><summary>Ответ</summary>В JSON хранится строковое значение SEGMENT_ID.</details>

3. Зачем условие на точке?
   <details><summary>Ответ</summary>Оно отделяет повторную запись от первой.</details>

4. Что опасно вычислять в Evaluate?
   <details><summary>Ответ</summary>Методы с побочными эффектами меняют ход программы.</details>

5. Что означает наличие IndexRequestContext?
   <details><summary>Ответ</summary>Данные запроса подготовлены. Факт отправки требует отдельной проверки.</details>
