# Учебная платформа по ORM и Hibernate

Проект для учебного задания по Spring Boot и JPA. Платформа хранит курсы с модулями и уроками, записи студентов, домашние задания, решения и оценки, тесты и результаты.

## Запуск на Linux с Docker Compose

Нужны Docker Engine и плагин Docker Compose. Для Ubuntu есть [инструкция по их установке](https://docs.docker.com/engine/install/ubuntu/). Если у вашего пользователя уже есть доступ к Docker, команды можно выполнять без `sudo`.

В терминале откройте папку проекта с файлом `compose.yaml`. Создайте `.env` с паролем PostgreSQL и запустите сервисы.

~~~bash
if [ ! -f .env ]; then
  (umask 077; printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 24)" > .env)
fi

sudo docker compose up --build -d
sudo docker compose ps
sudo docker compose logs -f app
~~~

При первой сборке Docker скачает зависимости Maven, соберёт проект и запустит тесты. Профиль `dev` заполнит пустую базу демоданными. Когда приложение запустится, нажмите `Ctrl+C`, чтобы выйти из просмотра логов, и проверьте API.

~~~bash
curl -fsS http://127.0.0.1:8080/api/courses
~~~

В ответе должен появиться курс «Основы Hibernate». На той же машине интерфейс доступен по адресу [http://localhost:8080](http://localhost:8080).

### Остановка

В папке проекта выполните `sudo docker compose down`. Данные сохранятся в томе PostgreSQL. Храните `.env` с тем же паролем для повторного запуска.

## Запуск на Linux через Maven

Нужны Java 17+, Maven 3.9 и работающий PostgreSQL. Создайте пустую базу `learning` и выдайте своему пользователю права на создание таблиц в схеме. Hibernate создаёт и обновляет таблицы автоматически.

~~~bash
export DB_URL='jdbc:postgresql://localhost:5432/learning'
read -r -p 'Пользователь PostgreSQL: ' DB_USER
read -r -s -p 'Пароль PostgreSQL: ' DB_PASSWORD
printf '\n'
export DB_USER DB_PASSWORD
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
~~~

В IntelliJ IDEA откройте `pom.xml` как Maven-проект и укажите те же переменные в конфигурации запуска класса `LearningPlatform`. Профиль `dev` включает демоданные. Профиль `test` выбирает отдельную тестовую базу.

## Сценарий в браузере

В каталоге откройте «Основы Hibernate». Илья уже записан и получил оценку за первую работу. Мария может записаться на курс, сдать свою работу и пройти тест. В интерфейсе также доступны материалы, расписание и последний результат теста. Курсы, уроки, задания и тесты создаются через API.

## REST API

Все пути начинаются с `/api`. При создании ресурса через `POST` приложение возвращает `201 Created` и заголовок `Location`. Удаление возвращает `204 No Content`. Ошибки приходят в формате `application/problem+json`. Код `400` означает неверный ввод, `403` нарушение правил роли или записи, `404` отсутствие ресурса, `409` дубликат или конфликт состояния.

| Ресурс | Методы и пути |
| --- | --- |
| Пользователи, категории, теги и курсы | `GET, POST /users`, `/categories`, `/tags`, `/courses`. Для элемента `GET, PUT, DELETE /{коллекция}/{id}`. Список курсов поддерживает `?categoryId=...`. |
| Профиль | `GET, PUT, DELETE /users/{id}/profile`. `PUT` создаёт или обновляет профиль. |
| Модули и уроки | `GET, POST /courses/{id}/modules`, `GET, POST /modules/{id}/lessons`. `GET, PUT, DELETE /modules/{id}` и `/lessons/{id}`. |
| Материалы и расписание | `GET, POST /lessons/{id}/materials`, `GET, POST /courses/{id}/sessions`. `GET, PUT, DELETE /materials/{id}` и `/sessions/{id}`. |
| Записи | `GET, POST /courses/{id}/enrollments`, `GET, PUT, DELETE /courses/{id}/enrollments/{studentId}`, `GET /users/{id}/enrollments`. |
| Отзывы | `GET, POST /courses/{id}/reviews`, `GET, PUT, DELETE /reviews/{id}`. |
| Задания | `GET, POST /lessons/{id}/assignments`, `GET, PUT /assignments/{id}`, `DELETE /assignments/{id}?teacherId=...`. |
| Решения и оценки | `GET, POST /assignments/{id}/submissions`, `GET /users/{id}/submissions`, `GET /submissions/{id}`, `PUT /submissions/{id}/grade`. |
| Тесты | `GET, POST /modules/{id}/quiz`, `GET, PATCH /quizzes/{id}`, `DELETE /quizzes/{id}?teacherId=...`. `PATCH` меняет название. |
| Попытки | `GET, POST /quizzes/{id}/attempts`, `GET /quiz-attempts/{id}`, `GET /users/{id}/quiz-attempts`. |

### Сценарий проверки в Linux

Выполните команды на машине, где запущено приложение с профилем `dev`. Понадобятся `curl` и `jq`. На Ubuntu их можно установить командой `sudo apt install curl jq`.

~~~bash
api='http://127.0.0.1:8080/api'

send_json() {
  curl -fsS -X "$1" -H 'Content-Type: application/json' --data "$3" "$api$2"
}

users=$(curl -fsS "$api/users")
teacher=$(jq -er '.[] | select(.email == "teacher@example.test") | .id' <<< "$users")
student=$(jq -er '.[] | select(.email == "maria@example.test") | .id' <<< "$users")
category=$(curl -fsS "$api/categories" | jq -er '.[0].id')

course=$(send_json POST /courses "$(jq -nc --argjson teacher "$teacher" --argjson category "$category" \
  '{title:"Практика ORM",description:"Работа со связями",teacherId:$teacher,categoryId:$category}')" | jq -er '.id')
module=$(send_json POST "/courses/$course/modules" '{"title":"JPA","position":1}' | jq -er '.id')
lesson=$(send_json POST "/modules/$module/lessons" \
  '{"title":"Сущности","content":"Урок про @Entity","position":1}' | jq -er '.id')
send_json POST "/courses/$course/enrollments" "{\"studentId\":$student}" | jq .

assignment=$(send_json POST "/lessons/$lesson/assignments" \
  "{\"teacherId\":$teacher,\"title\":\"Практика\",\"description\":\"Опишите сущность\",\"maxScore\":10}" | jq -er '.id')
submission=$(send_json POST "/assignments/$assignment/submissions" \
  "{\"studentId\":$student,\"content\":\"Использую @Entity и @Id.\"}" | jq -er '.id')
send_json PUT "/submissions/$submission/grade" \
  "{\"teacherId\":$teacher,\"score\":9,\"feedback\":\"Добавьте пример связи.\"}" | jq .

quiz=$(send_json POST "/modules/$module/quiz" "$(jq -nc --argjson teacher "$teacher" \
  '{teacherId:$teacher,title:"Тест по JPA",questions:[{
    text:"Какая аннотация задаёт первичный ключ?",type:"SINGLE_CHOICE",
    options:[{text:"@Id",correct:true},{text:"@Column",correct:false}]
  }]}')")
quiz_id=$(jq -er '.id' <<< "$quiz")
question_id=$(jq -er '.questions[0].id' <<< "$quiz")
option_id=$(jq -er '.questions[0].options[0].id' <<< "$quiz")
send_json POST "/quizzes/$quiz_id/attempts" \
  "$(jq -nc --argjson student "$student" --arg question "$question_id" --argjson option "$option_id" \
  '{studentId:$student,answers:{($question):[$option]}}')" | jq .

curl -fsS "$api/courses/$course" | jq .
curl -fsS "$api/users/$student/submissions" | jq .
curl -fsS "$api/quizzes/$quiz_id/attempts" | jq .
~~~

После выполнения в решении будет оценка 9 из 10, а в попытке теста — 1 из 1. Каждый запуск создаёт новый курс.

Время передаётся в ISO 8601, например `2027-01-15T12:00:00Z`. Событие принимает `title`, `startsAt`, `endsAt`, материал принимает `title` и `url`. Пользователь принимает `name`, `email` и `role` (`STUDENT`, `TEACHER`, `ADMIN`), профиль принимает `bio` и необязательный `avatarUrl`. Тег и категория принимают `name`. В записи можно обновить `status` до `ACTIVE` или `COMPLETED`. Для отзыва передайте `studentId`, `rating` от 1 до 5 и `comment`.

## Модель и архитектура

В проекте 17 сущностей JPA и отдельный `JpaRepository` для каждой. Зависимости между слоями идут от REST-контроллеров к транзакционным сервисам, затем к репозиториям и сущностям. Контроллеры валидируют JSON, сервисы применяют правила предметной области и формируют DTO. Страница в браузере обращается к тому же API.

- Профиль и тест модуля используют связь один к одному. Курс и тег используют `@ManyToMany`. Связь между студентом и курсом реализует отдельная сущность `Enrollment` со статусом и датой.
- Удаление курса каскадно удаляет его содержимое и результаты. Общие теги, категория и пользователи сохраняются. Удаление пользователя или категории при наличии зависимых данных ограничивается внешними ключами.
- Пара «курс и студент» в записи и пара «задание и студент» в решении уникальны в базе. При оценивании верхняя граница балла равна максимуму задания. Для теста полный набор верных вариантов даёт один балл за вопрос. Разрешены повторные попытки, сохраняются время и итог каждой.
- Коллекции загружаются лениво, `spring.jpa.open-in-view=false`. Например, прямой вызов `course.getModules().size()` после закрытия сессии приводит к `LazyInitializationException`. В `CatalogService.getCourse` модули и уроки читаются внутри транзакции и преобразуются в DTO.
- Учётные записи в учебном проекте представлены ролями и идентификаторами из запроса. Для демонстрации используйте локальный запуск.

## Тестирование

~~~bash
mvn verify
~~~

Интеграционные тесты поднимают контекст Spring и H2 в режиме PostgreSQL. Они проверяют создание схемы и демоданных, CRUD курсов, каскады, связи с тегами, запись и отписку, уникальность на уровне базы, оценивание, прохождение теста, ленивую загрузку и обработку неправильных запросов. Юнит-тесты проверяют подсчёт баллов за один или несколько выбранных ответов. Отчёты Maven находятся в `target/surefire-reports`.

Файл `.github/workflows/ci.yml` задаёт проверку в GitHub Actions. При push и pull request GitHub запускает сборку, тесты и проверку конфигурации Docker Compose. Для запуска на Linux достаточно Dockerfile и Compose. Dockerfile собирает и тестирует проект перед упаковкой приложения.


Последняя локальная проверка прошла успешно. Maven выполнил 21 тест без ошибок. На PostgreSQL 16 дополнительно проверены запуск с демоданными и основные операции через REST API. В браузере проверены запись на курс, отправка домашнего задания и сохранение результата теста.
