# ORM-фреймворки для Java

Веб-приложение (учебная платформа) на базе Spring Boot, которое использует Hibernate/JPA для доступа к базе данных PostgreSQL. Приложение обеспечивает хранение структуры курсов и учебных материалов, управление пользователями (студентами и преподавателями), а также процессы обучения: запись на курс, выполнение домашних заданий, прохождение тестов.


## Технологический стек

* Java 17
* Spring Boot 3.4
* PostgreSQL 16
* Swagger API
* JUnit 5
* Spring Boot Test
* MockMvc
* Testcontainers
* Docker


## Запуск проекта

```bash
docker compose up --build -d
```

Для пересоздания базы с нуля:

```bash
docker compose down -v && docker compose up --build -d
```

## Функционал

Список эндпоинтов доступен по адресу: http://localhost:8080/swagger-ui/index.html

| Контроллер | Базовый путь | Реализованные маршруты |
| :--- | :--- | :--- |
| UserController | `/api/users` | `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/stats` |
| ProfileController | `/api/profiles` | `POST /`, `GET /user/{userId}`, `PUT /{id}`, `DELETE /{id}` |
| CategoryController | `/api/categories` | `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| TagController | `/api/tags` | `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `POST /{id}/course/{courseId}`, `DELETE /{id}/course/{courseId}`  |
| CourseReviewController | `/api/reviews` | `POST /`, `GET /course/{courseId}`, `PUT /{id}`, `DELETE /{id}` |
| CourseController | `/api/courses` | Курсы: `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /category/{id}`, `GET /teacher/{id}`, `GET /{courseId}/modules`<br>Модули: `POST /modules`, `PUT /modules/{id}`, `DELETE /modules/{id}`<br>Уроки: `POST /modules/lessons`, `GET /modules/{moduleId}/lessons`, `PUT /modules/lessons/{id}`, `DELETE /modules/lessons/{id}` |
| EnrollmentController | `/api/enrollments` | `POST /`, `PUT /cancel`, `GET /student/{userId}`, `GET /course/{courseId}` |
| AssignmentController | `/api/assignments` | `POST /`, `GET /lesson/{lessonId}`, `PUT /{id}`, `DELETE /{id}` |
| SubmissionController | `/api/submissions` | `POST /`, `PATCH /{submissionId}/grade`, `GET /{id}`, `GET /assignment/{assignmentId}`, `GET /student/{studentId}` |
| QuizController | `/api/quizzes` | Тесты: `POST /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`, `GET /module/{moduleId}`<br>Вопросы и ответы: `POST /questions`, `GET /questions/{id}`, `PUT /questions/{id}`, `DELETE /questions/{id}`, `POST /options`, `GET /options/{id}`, `PUT /options/{id}`, `DELETE /options/{id}`<br>Прохождение: `POST /submit`, `GET /{quizId}/submissions`, `GET /submissions/student/{studentId}` |


### Демо-данные

При старте data.sql создаёт:
- преподавателя (id=1), студента (id=2) и их профили;
- категорию "Программирование" (id=1) и теги;
- курс "Основы Hibernate и JPA" (id=1) с модулями, уроками, домашним заданием (id=1) и тестом (id=1) с вопросами и вариантами ответов.

Аутентификация на уровне HTTP отсутствует: идентификатор инициатора (`teacherId`, `studentId`, `userId`) передаётся в запросе.


### Примеры запросов

```bash
# Список курсов и общая статистика студента
curl -s http://localhost:8080/api/courses
curl -s http://localhost:8080/api/users/2/stats

# Запись студента (id=2) на курс (id=1)
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"userId": 2, "courseId": 1}'

# Отправка решения ДЗ и выставление оценки преподавателем (id=1)
curl -X POST http://localhost:8080/api/submissions \
  -H "Content-Type: application/json" \
  -d '{"assignmentId": 1, "studentId": 2, "content": "https://github.com"}'

curl -X PATCH http://localhost:8080/api/submissions/1/grade \
  -H "Content-Type: application/json" \
  -d '{"teacherId": 1, "score": 95, "feedback": "Работа принята"}'
```


## Тестирование

Проект покрыт интеграционными тестами (`UserIT`, `CourseIT`, `EnrollmentIT`, `AssignmentIT`, `SubmissionIT`, `QuizIT`, `LazyLoadingIT`), модульным (`QuizSubmissionServiceTest`) выполняемыми на изолированном контейнере PostgreSQL 16 с помощью Testcontainers:

```bash
mvn test
```


Для прохождения автотестов подключен CI.


## Архитектура

```
.
├── src/main
│   ├── java
│   │   └── org
│   │       └── orm_project
│   │           ├── controller
│   │           ├── dto
│   │           │   ├── request
│   │           │   └── response
│   │           ├── entity
│   │           │   └── enums
│   │           ├── exceptions
│   │           ├── mapper
│   │           ├── repository
│   │           └── service
│   └── resources
│       └── database
└── test
    └── java
        └── org
            └── orm_project
                ├── integration
                └── unit

```

## Особенности реализации ORM и транзакций

- Типы связей:
  - `1:1` — `User` <-> `Profile` (владеющая сторона — `Profile` с внешним ключом `user_id`).
  - `1:M` / `M:1` — `Category -> Course`, `Course -> Module -> Lesson -> Assignment`, `Quiz -> Question -> AnswerOption`, а также промежуточные сущности `Enrollment`, `Submission`, `QuizSubmission` и `CourseReview`.
  - `M:M` — `Course <-> Tag` через связующую таблицу `course_tag`.
- Ленивая загрузка (`FetchType.LAZY`) и проблема `N+1`: все ассоциации настроены как ленивые (`open-in-view: false`). Для выборки связанных коллекций без `LazyInitializationException` используются JPQL-запросы с `JOIN FETCH` и транзакционные границы `@Transactional(readOnly = true)` с маппингом в DTO внутри сервисов. Поведение ленивой загрузки вне транзакции проверено в `LazyLoadingIT`.
- Каскадные операции (`CascadeType` и `orphanRemoval`): каскадное удаление настроено для зависимых сущностей (`Course -> Module -> Lesson -> Assignment`, `Quiz -> Question -> AnswerOption`, `User -> Profile / Enrollment / Submission / QuizSubmission`). На связи `Course <-> Tag` и для курсов преподавателя (`User -> coursesTaught`) каскадное удаление отключено.



## Модель базы данных


![Модель](./img/scheme.png)