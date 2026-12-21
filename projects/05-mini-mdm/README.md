# Mini MDM Platform

Итоговый проект второй части. Товар приходит из XML или ручной формы, попадает в PostgreSQL, а затем становится виден в поиске. Твоя задача — реализовать обе записи через общую проверку и понять, что увидит клиент между записью и доставкой события.

1. Прочитай [SPEC.md](SPEC.md) и пройди [шесть этапов](MILESTONES.md).
2. Работай в [exercises](exercises/src/main/java/course/mdm/Platform.java). В [Api](shared/src/main/java/course/mdm/Api.java) уже описаны маршруты, а в [App](shared/src/main/java/course/mdm/App.java) собраны зависимости.
3. Сверяйся с [эталоном](solutions/src/main/java/course/mdm/Platform.java) после своей попытки. В режиме -Psolutions Gradle заменяет только исходники реализации.

## Проверка

Нужны JDK 21 и Docker Desktop в режиме Linux-контейнеров. Все команды ниже запускаются из корня курса. В первый раз Docker скачает образы PostgreSQL 16, OpenSearch 2.14 и Tomcat 9. Убедись, что Docker хватает памяти. Подготовленная база первой части не используется.

~~~powershell
.\gradlew.bat :p05-mini-mdm:test
.\gradlew.bat :p05-mini-mdm:test -Psolutions
~~~

Тесты разворачивают WAR в отдельном Tomcat на случайном порту. Compose для тестов запускать не нужно. Если проверка не стартовала, проверь `docker info` и отчёт `projects/05-mini-mdm/build/reports/tests/test/index.html`.

## Локальный запуск

Для запуска эталона выполни команды в PowerShell. Чтобы запустить свой код, убери -Psolutions. Если сборка WAR менялась после запуска, пересоздай контейнер api.

~~~powershell
.\gradlew.bat :p05-mini-mdm:war -Psolutions
$compose = "projects/05-mini-mdm/docker-compose.yml"
docker compose -f $compose up -d
docker compose -f $compose logs -f api
~~~

Дождись строки Server startup и нажми Ctrl+C для выхода из просмотра логов. Приложение продолжит работать. Контейнеры БД и поиска доступны только в сети Compose. Порт приложения привязан к 127.0.0.1. Локальный стенд не предназначен для публикации в сеть.

~~~powershell
$api = "http://127.0.0.1:8095/mdm/api/products"
curl.exe -sS -H "Content-Type: application/xml" --data-binary "@projects/05-mini-mdm/catalog.xml" "$api/import"
curl.exe -sS -X POST "$api/sync"
curl.exe -sS -G --data-urlencode "q=Чай" "$api/search"
curl.exe -sS "$api/A"
~~~

В новой базе импорт возвращает COMPLETED, синхронизация обрабатывает два события, поиск находит A с остатком 5. Повтори загрузку того же файла. Увидишь прежний id, а при следующей синхронизации — 0 новых событий.

Для остановки используй `docker compose -f $compose down`. Данные остаются в томах. При повторном запуске на той же базе результаты зависят от предыдущих импортов. Если порт занят, перед запуском укажи `$env:MDM_PORT = "8096"` и замени порт в $api.

## Как читать проект

- [Схема](shared/src/main/resources/catalog.xsd) и [пример](catalog.xml) определяют формат обмена.
- [BatchRuntime](shared/src/main/java/course/mdm/BatchRuntime.java) создаёт инфраструктуру Spring Batch и менеджер транзакций.
- [LocalBus](shared/src/main/java/course/mdm/LocalBus.java) запускает ActiveMQ и один локальный узел Hazelcast. После остановки их содержимое исчезает. Необработанные события доступны в outbox.
- [SearchHttp](shared/src/main/java/course/mdm/SearchHttp.java) выполняет запросы к OpenSearch. Индекс создаётся в App.
- [PlatformTest](exercises/src/test/java/course/mdm/PlatformTest.java) проверяет HTTP-контракт и состояние данных независимо от внутреннего устройства твоего решения.
