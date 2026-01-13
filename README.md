# Link Shortener Service

Консольный сервис для сокращения URL-ссылок с управлением лимитами переходов и временем жизни.

## Возможности

- Генерация уникальных коротких ссылок для каждого пользователя
- Лимит переходов по ссылке с автоматической блокировкой
- Автоматическое удаление просроченных ссылок (TTL)
- UUID-идентификация пользователей без авторизации
- Управление ссылками: создание, просмотр, редактирование, удаление
- Автоматическое открытие ссылок в браузере
- Конфигурация через `application.properties`
- Мультипользовательский режим

## Технологии

- Java 17
- Maven
- JUnit 5 + Mockito (для тестирования)

## Требования

- JDK 17 или выше
- Maven 3.6+
- IntelliJ IDEA (рекомендуется)



## Запуск через Intellij IDEA
- Открыть проект в IDEA
- Найти класс `Main.java`
- Правый клик → Run 'Main.main()'

## Использование

### Первый запуск

При первом запуске вам будет предложено:
- Ввести существующий UUID для восстановления сессии
- Или нажать Enter для создания нового пользователя

**Сохраните ваш UUID!** Он понадобится для доступа к вашим ссылкам в будущем.

### Доступные команды

1. Create - создать новую короткую ссылку, пример: create
2. List - Показать все созданные ссылки, пример: list
3. Open - Открыть ссылку в браузере, пример: open ABC321
4. Delete - Удалить ссылку, пример: delete ABC321
5. Edit - Изменить лимит переходов, пример: edit ABC321
6. Cleanup - Удалить просроченные ссылки, пример: cleanup
7. Help - Показать справку, пример: help
8. Exit / Quit - Выйти из приложения, пример: exit

### Примеры использования

**Создание короткой ссылки:**
```
> create
Enter original URL: https://www.example.com/very-long-url
Enter click limit (or press Enter for default): 50

✓ Short link created successfully!
  Original URL: https://www.example.com/very-long-url
  Short URL: clck.ru/AbC123
  Click limit: 50
  Expires at: 2026-01-15T14:30:00
```

**Просмотр всех ссылок:**
```
> list

=== Your Links ===

1. AbC123 [✓ Active]
   URL: https://www.example.com/very-long-url
   Clicks: 5/50
   Expires: 2026-01-15T14:30:00
   Full URL: clck.ru/AbC123
```

**Открытие ссылки:**
```
> open AbC123

✓ Opening link in browser...
```

## Конфигурация

Настройки находятся в `src/main/resources/application.properties`:

```properties
# Время жизни ссылки (часы)
link.ttl.hours=24

# Лимит переходов по умолчанию
link.default.click.limit=100

# Длина короткого кода
link.short.length=6

# Базовый URL для коротких ссылок
app.base.url=clck.ru/
```

## Архитектура проекта

```
com.linkshortener/
├── Main.java                    # Точка входа
├── model/                       # Модели данных
│   ├── Link.java               # Модель ссылки
│   └── User.java               # Модель пользователя
├── repository/                  # Слой данных
│   ├── LinkRepository.java     # Хранилище ссылок
│   └── UserRepository.java     # Хранилище пользователей
├── service/                     # Бизнес-логика
│   ├── LinkService.java        # Управление ссылками
│   ├── UserService.java        # Управление пользователями
│   └── NotificationService.java # Уведомления
├── config/                      # Конфигурация
│   └── AppConfig.java          # Загрузка настроек
└── cli/                         # Командный интерфейс
    └── CommandHandler.java     # Обработка команд
```