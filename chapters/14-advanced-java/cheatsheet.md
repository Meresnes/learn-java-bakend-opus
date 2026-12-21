# Шпаргалка 14 · Advanced Java — Reflection, аннотации и файлы

| Задача | Запись |
|---|---|
| Тип известен заранее | `Product.class` |
| Тип полученного объекта | `value.getClass()` |
| Собственные поля всех уровней доступа | `getDeclaredFields()` |
| Только публичные поля, включая наследуемые | `getFields()` |
| Проверить static | `Modifier.isStatic(field.getModifiers())` |
| Прочитать метку | `field.getAnnotation(Column.class)` |
| Создать объект | `type.getDeclaredConstructor().newInstance()` |
| Записать значение | `field.set(target, value)` |
| Составить адрес | `dir.resolve(name).normalize()` |
| Открыть текст | `Files.newBufferedReader(path, StandardCharsets.UTF_8)` |
| Сохранить пустой хвост | `line.split("\\t", -1)` |
| Передать товар | `sink.accept(product)` |

**Диагностика.** Если импорт сдвинул столбцы, сравни число заголовков и ячеек до преобразования. Если кириллица испорчена уже в заголовке, проверь байты и кодировку. Если поле осталось пустым, проверь аннотацию и совпадение заголовка с учётом регистра.

[К урокам и вопросам](README.md)
