# Шпаргалка 15 · Spring Framework — контексты, AOP и события

| Задача | Запись |
|---|---|
| Пустой контейнер | `new AnnotationConfigApplicationContext()` |
| Конфигурация | `context.register(Config.class)` |
| Бин с именем | `context.registerBean("id", Type.class, factory)` |
| Общий контекст | `child.setParent(root)` |
| Запуск | `context.refresh()` |
| Локальное имя | `context.containsLocalBean("id")` |
| Поиск по иерархии | `context.getBean("id")` |
| Прокси | `new ProxyFactory(target)` |
| Добавить совет | `factory.addAdvice(interceptor)` |
| Продолжить вызов | `call.proceed()` |
| Публикация | `publisher.publishEvent(event)` |
| Подписка | `@EventListener` |

**Диагностика.** Сначала выясни, кто создал объект. Затем проверь контекст и получателя вызова. Если метод срабатывает, а аудит молчит, поставь точки останова в перехватчике и в самом методе. Сравни стек вызовов для внешнего вызова и вызова через this.

[К урокам и вопросам](README.md)
