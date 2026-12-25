package ru.ormcourse.platform.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.platform.entity.QuestionType;
import ru.ormcourse.platform.entity.Role;
import ru.ormcourse.platform.repository.AccountRepository;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views.QuizView;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@Profile("dev")
public class DemoData implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoData.class);
    private final AccountRepository accounts;
    private final CatalogService catalog;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final QuizService quizzes;

    public DemoData(AccountRepository accounts, CatalogService catalog, EnrollmentService enrollments,
                    AssignmentService assignments, QuizService quizzes) {
        this.accounts = accounts;
        this.catalog = catalog;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.quizzes = quizzes;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (accounts.count() != 0) {
            return;
        }

        long teacher = catalog.createAccount(new AccountInput("Анна Орлова", "teacher@example.test", Role.TEACHER)).id();
        long student = catalog.createAccount(new AccountInput("Илья Соколов", "student@example.test", Role.STUDENT)).id();
        catalog.createAccount(new AccountInput("Мария Ким", "maria@example.test", Role.STUDENT));
        catalog.saveProfile(teacher, new ProfileInput("Преподаватель курса по ORM", null));
        long category = catalog.createCategory(new NameInput("Программирование")).id();
        long tag = catalog.createTag(new NameInput("Hibernate")).id();
        long course = catalog.createCourse(new CourseInput("Основы Hibernate",
                "JPA-сущности, связи и транзакции", category, teacher, Set.of(tag))).id();

        long mapping = catalog.createModule(course, new ModuleInput("Отображение сущностей", 1)).id();
        long fetching = catalog.createModule(course, new ModuleInput("Работа со связями", 2)).id();
        long lesson = catalog.createLesson(mapping, new LessonInput("Модель JPA", "Назначение @Entity и @Id.", 1)).id();
        catalog.createLesson(fetching, new LessonInput("Ленивая загрузка", "Коллекция загружается при обращении.", 1));
        catalog.createMaterial(lesson, new MaterialInput("Справочник Jakarta Persistence",
                "https://jakarta.ee/specifications/persistence/"));
        Instant startsAt = Instant.now().plusSeconds(86_400);
        catalog.createSession(course, new SessionInput("Разбор модели", startsAt, startsAt.plusSeconds(3600)));

        enrollments.enroll(course, student);
        long assignment = assignments.createAssignment(lesson,
                new AssignmentInput(teacher, "Первая сущность", "Опишите сущность с первичным ключом.", null, 10)).id();
        long submission = assignments.submit(assignment, new SubmissionInput(student, "Использую @Entity и @Id.")).id();
        assignments.grade(submission, new GradeInput(teacher, 9, "Добавьте стратегию генерации ключа."));
        enrollments.createReview(course, new ReviewInput(student, 5, "Понятный пример связи."));

        QuizView quiz = quizzes.create(mapping, new QuizInput(teacher, "Проверка по JPA", List.of(
                new QuestionInput("Какая аннотация задаёт первичный ключ?", QuestionType.SINGLE_CHOICE,
                        List.of(new OptionInput("@Id", true), new OptionInput("@Column", false))))));
        var question = quiz.questions().get(0);
        quizzes.take(quiz.id(), new AttemptInput(student, Map.of(question.id(), Set.of(question.options().get(0).id()))));
        log.info("Created the demonstration course {}", course);
    }
}
