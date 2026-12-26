INSERT INTO users (id, name, email, role)
VALUES (1, 'Иван Преподаватель', 'teacher@lms.ru', 'TEACHER'),
       (2, 'Анна Студентка', 'student@lms.ru', 'STUDENT') ON CONFLICT DO NOTHING;

INSERT INTO profiles (id, user_id, bio, avatar_url)
VALUES (1, 1, 'Senior Java Developer и автор курсов по ORM', 'https://example.com'),
       (2, 2, 'Изучаю Java и Spring Boot', 'https://example.com') ON CONFLICT DO NOTHING;

INSERT INTO categories (id, name)
VALUES (1, 'Программирование'),
       (2, 'Базы данных') ON CONFLICT DO NOTHING;

INSERT INTO tags (id, name)
VALUES (1, 'Java'),
       (2, 'Hibernate'),
       (3, 'Spring Boot') ON CONFLICT DO NOTHING;

INSERT INTO courses (id, title, description, duration, start_date, category_id, teacher_id)
VALUES (1, 'Основы Hibernate и JPA', 'Практический курс по работе с ORM в Java', 365, '2026-09-01', 1,
        1) ON CONFLICT DO NOTHING;

INSERT INTO course_tag (course_id, tag_id)
VALUES (1, 1),
       (1, 2) ON CONFLICT DO NOTHING;

INSERT INTO modules (id, course_id, title, order_index, description)
VALUES (1, 1, 'Введение в ORM и сущности', 1, 'Аннотации JPA и маппинг таблиц'),
       (2, 1, 'Связи и ленивая загрузка', 2, 'OneToMany, ManyToMany и FetchType.LAZY') ON CONFLICT DO NOTHING;

INSERT INTO lessons (id, module_id, title, content, video_url)
VALUES (1, 1, 'Первая сущность @Entity', 'Разбор @Id, @Table и @Column', 'https://example.com'),
       (2, 2, 'Проблема N+1 и JOIN FETCH', 'Оптимизация запросов в Hibernate',
        'https://example.com') ON CONFLICT DO NOTHING;

INSERT INTO assignments (id, lesson_id, title, description, due_date, max_score)
VALUES (1, 1, 'Создать модель User и Profile', 'Реализовать связь OneToOne', '2027-10-01', 100) ON CONFLICT DO NOTHING;

INSERT INTO quizzes (id, module_id, title, time_limit)
VALUES (1, 1, 'Тест по основам JPA', 15) ON CONFLICT DO NOTHING;

INSERT INTO questions (id, quiz_id, text, type)
VALUES (1, 1, 'Какая стратегия загрузки по умолчанию у @OneToMany?', 'SINGLE_CHOICE'),
       (2, 1, 'Какая аннотация задает первичный ключ сущности?', 'SINGLE_CHOICE') ON CONFLICT DO NOTHING;

INSERT INTO answer_options (id, question_id, text, is_correct)
VALUES (1, 1, 'FetchType.LAZY', true),
       (2, 1, 'FetchType.EAGER', false),
       (3, 2, '@Id', true),
       (4, 2, '@Column', false) ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE(MAX(id), 1))
FROM users;
SELECT setval(pg_get_serial_sequence('profiles', 'id'), COALESCE(MAX(id), 1))
FROM profiles;
SELECT setval(pg_get_serial_sequence('categories', 'id'), COALESCE(MAX(id), 1))
FROM categories;
SELECT setval(pg_get_serial_sequence('tags', 'id'), COALESCE(MAX(id), 1))
FROM tags;
SELECT setval(pg_get_serial_sequence('courses', 'id'), COALESCE(MAX(id), 1))
FROM courses;
SELECT setval(pg_get_serial_sequence('modules', 'id'), COALESCE(MAX(id), 1))
FROM modules;
SELECT setval(pg_get_serial_sequence('lessons', 'id'), COALESCE(MAX(id), 1))
FROM lessons;
SELECT setval(pg_get_serial_sequence('assignments', 'id'), COALESCE(MAX(id), 1))
FROM assignments;
SELECT setval(pg_get_serial_sequence('quizzes', 'id'), COALESCE(MAX(id), 1))
FROM quizzes;
SELECT setval(pg_get_serial_sequence('questions', 'id'), COALESCE(MAX(id), 1))
FROM questions;
SELECT setval(pg_get_serial_sequence('answer_options', 'id'), COALESCE(MAX(id), 1))
FROM answer_options;
