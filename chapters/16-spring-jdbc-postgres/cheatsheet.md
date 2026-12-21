# Шпаргалка 16 · Spring JDBC и продвинутый PostgreSQL

| Задача | Запись |
|---|---|
| Один скаляр | `jdbc.queryForObject(sql, Long.class, arg)` |
| Список объектов | `jdbc.query(sql, mapper, arg)` |
| Изменение данных | `jdbc.update(sql, arg)` |
| Пакет | `jdbc.batchUpdate(sql, rows)` |
| Список ключей | `IN (:codes)` |
| Граница записи | `tx.executeWithoutResult(callback)` |
| Запланировать откат | `status.setRollbackOnly()` |
| Присоединиться к текущей операции | `PROPAGATION_REQUIRED` |
| Независимая фиксация | `PROPAGATION_REQUIRES_NEW` |
| Заблокировать без ожидания | `FOR UPDATE NOWAIT` |
| Назвать подзапрос | `WITH t AS (...)` |
| Номер в группе | `row_number() OVER (PARTITION BY code ORDER BY id DESC)` |
| Фактический план | `EXPLAIN (ANALYZE, BUFFERS) SELECT ...` |

**Чтение плана.** Найди источник строк, фильтр и сортировку. Сравни ожидаемое число строк с actual rows. Для общего числа обработанных строк учитывай loops. Не сравнивай cost с миллисекундами. ANALYZE исполняет команду.

[К урокам и вопросам](README.md)
