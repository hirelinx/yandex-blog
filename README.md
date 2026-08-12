# YandexBlog — бэкенд

REST API блога на Spring Boot 3. Данные хранятся в SQLite, изображения постов — в локальной директории.

## Требования

- **Java 21**
- Gradle не нужен отдельно — в репозитории есть Gradle Wrapper (`./gradlew`)

## Сборка

Скомпилировать проект и собрать артефакты:

```bash
./gradlew build
```

Собрать исполняемый JAR:

```bash
./gradlew bootJar
```

JAR появится в `build/libs/yandex-blog-1.0-SNAPSHOT.jar`.

## Тесты

Запустить все тесты:

```bash
./gradlew test
```

Тесты используют отдельную SQLite-базу и временную директорию для загрузок (см. `src/test/resources/application.properties`).

## Запуск

При старте приложение автоматически создаёт таблицы из `src/main/resources/schema.sql`.

### Профиль `dev` (локальная разработка)

SQLite-база: `~/identifier.sqlite`  
Директория для изображений: `~/uploads/`

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Или из JAR:

```bash
java -jar build/libs/yandex-blog-1.0-SNAPSHOT.jar --spring.profiles.active=dev
```

### Профиль `prod`

Параметры подключения к БД задаются переменными окружения:

| Переменная | Описание |
|---|---|
| `DB_URL` | JDBC URL |
| `DB_USER` | Имя пользователя |
| `DB_PASS` | Пароль |

```bash
export DB_URL=jdbc:sqlite:/path/to/database.sqlite
export DB_USER=
export DB_PASS=

java -jar build/libs/yandex-blog-1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

По умолчанию сервер слушает порт **8080**. CORS разрешён для origin `http://localhost`.

## Использование API

Базовый URL: `http://localhost:8080`

Все запросы и ответы — JSON, если не указано иное.

### Посты

#### Поиск постов (с пагинацией)

```http
GET /api/posts?search={строка}&pageNumber={номер}&pageSize={размер}
```

```bash
curl 'http://localhost:8080/api/posts?search=java&pageNumber=1&pageSize=10'
```

Ответ:

```json
{
  "posts": [
    {
      "id": 1,
      "title": "Заголовок",
      "text": "Текст поста",
      "tags": ["java", "spring"],
      "likesCount": 0,
      "commentsCount": 0
    }
  ],
  "hasPrev": false,
  "hasNext": false,
  "lastPage": 1
}
```

#### Получить пост

```http
GET /api/posts/{id}
```

#### Создать пост

```http
POST /api/posts
Content-Type: application/json
```

```bash
curl -X POST http://localhost:8080/api/posts \
  -H 'Content-Type: application/json' \
  -d '{"title":"Новый пост","text":"Содержимое","tags":["demo"]}'
```

#### Обновить пост

```http
PUT /api/posts/{id}
Content-Type: application/json
```

Тело запроса: `id` в JSON должен совпадать с `{id}` в URL.

```bash
curl -X PUT http://localhost:8080/api/posts/1 \
  -H 'Content-Type: application/json' \
  -d '{"id":1,"title":"Обновлённый заголовок","text":"Новый текст","tags":["demo"]}'
```

#### Удалить пост

```http
DELETE /api/posts/{id}
```

#### Поставить лайк

```http
POST /api/posts/{id}/likes
```

Возвращает новое количество лайков.

#### Загрузить изображение поста

```http
PUT /api/posts/{id}/image
Content-Type: multipart/form-data
```

Поле формы: `image`. Файл сохраняется как `{id}.png`.

```bash
curl -X PUT http://localhost:8080/api/posts/1/image \
  -F 'image=@/path/to/picture.png'
```

#### Получить изображение поста

```http
GET /api/posts/{id}/image
```

Возвращает бинарное содержимое файла. Если изображения нет — `404`.

### Комментарии

Базовый путь: `/api/posts/{postId}/comments`

#### Список комментариев поста

```http
GET /api/posts/{postId}/comments
```

#### Получить комментарий

```http
GET /api/posts/{postId}/comments/{id}
```

#### Добавить комментарий

```http
POST /api/posts/{postId}/comments
Content-Type: application/json
```

`postId` в URL и в теле запроса должны совпадать.

```bash
curl -X POST http://localhost:8080/api/posts/1/comments \
  -H 'Content-Type: application/json' \
  -d '{"text":"Отличный пост!","postId":1}'
```

#### Обновить комментарий

```http
PUT /api/posts/{postId}/comments/{id}
Content-Type: application/json
```

`id` в JSON должен совпадать с `{id}` в URL.

#### Удалить комментарий

```http
DELETE /api/posts/{postId}/comments/{id}
```

## Структура проекта

```
src/main/java/ru/hirelinx/blog/
├── controller/     # REST-контроллеры
├── service/        # бизнес-логика
├── repository/     # доступ к SQLite
├── dto/            # объекты запросов и ответов
└── config/         # конфигурация Spring (БД, CORS, MVC)

src/main/resources/
├── application.properties       # общие настройки (директория загрузок)
├── application-dev.properties   # SQLite для разработки
├── application-prod.properties  # БД из переменных окружения
└── schema.sql                   # схема БД
```
