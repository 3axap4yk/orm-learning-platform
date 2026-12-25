package ru.ormcourse.platform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views;
import ru.ormcourse.platform.web.Views.AttemptView;
import ru.ormcourse.platform.web.Views.QuizView;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuizService {
    private final CourseModuleRepository modules;
    private final QuizRepository quizzes;
    private final AccountRepository accounts;
    private final EnrollmentRepository enrollments;
    private final QuizSubmissionRepository attempts;

    public QuizService(CourseModuleRepository modules, QuizRepository quizzes, AccountRepository accounts,
                       EnrollmentRepository enrollments, QuizSubmissionRepository attempts) {
        this.modules = modules;
        this.quizzes = quizzes;
        this.accounts = accounts;
        this.enrollments = enrollments;
        this.attempts = attempts;
    }

    @Transactional
    public QuizView create(long moduleId, QuizInput input) {
        CourseModule module = Access.require(modules, moduleId, "Модуль");
        Access.teacher(module.getCourse(), input.teacherId());
        if (quizzes.findByModuleId(moduleId).isPresent()) {
            throw PlatformException.conflict("В этом модуле уже есть тест.");
        }
        Quiz value = new Quiz();
        value.setModule(module);
        value.setTitle(input.title());
        for (QuestionInput question : input.questions()) {
            value.getQuestions().add(buildQuestion(value, question));
        }
        return Views.quiz(quizzes.saveAndFlush(value));
    }

    private Question buildQuestion(Quiz quiz, QuestionInput input) {
        long correct = input.options().stream().filter(OptionInput::correct).count();
        if (correct == 0 || (input.type() == QuestionType.SINGLE_CHOICE && correct != 1)) {
            throw PlatformException.invalid("Задайте один правильный ответ для SINGLE_CHOICE и хотя бы один для MULTIPLE_CHOICE.");
        }
        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(input.text());
        question.setType(input.type());
        for (OptionInput item : input.options()) {
            AnswerOption option = new AnswerOption();
            option.setQuestion(question);
            option.setText(item.text());
            option.setCorrect(item.correct());
            question.getOptions().add(option);
        }
        return question;
    }

    public QuizView get(long id) {
        return Views.quiz(Access.require(quizzes, id, "Тест"));
    }

    public QuizView getByModule(long moduleId) {
        return Views.quiz(quizzes.findByModuleId(moduleId)
                .orElseThrow(() -> PlatformException.missing("Тест модуля", moduleId)));
    }

    @Transactional
    public QuizView rename(long id, QuizTitleInput input) {
        Quiz value = Access.require(quizzes, id, "Тест");
        Access.teacher(value.getModule().getCourse(), input.teacherId());
        value.setTitle(input.title());
        return Views.quiz(value);
    }

    @Transactional
    public void delete(long id, long teacherId) {
        Quiz value = Access.require(quizzes, id, "Тест");
        Access.teacher(value.getModule().getCourse(), teacherId);
        quizzes.delete(value);
    }

    @Transactional
    public AttemptView take(long quizId, AttemptInput input) {
        Quiz quiz = Access.require(quizzes, quizId, "Тест");
        Account student = Access.require(accounts, input.studentId(), "Студент");
        Access.enrolled(enrollments, quiz.getModule().getCourse(), student);
        List<Question> questions = quiz.getQuestions();
        QuizSubmission value = new QuizSubmission();
        value.setQuiz(quiz);
        value.setStudent(student);
        value.setScore(QuizScoring.score(questions, input.answers()));
        value.setMaxScore(questions.size());
        value.setTakenAt(Instant.now());
        return Views.attempt(attempts.saveAndFlush(value));
    }

    public AttemptView getAttempt(long id) {
        return Views.attempt(Access.require(attempts, id, "Результат теста"));
    }

    public List<AttemptView> byQuiz(long quizId) {
        Access.require(quizzes, quizId, "Тест");
        return attempts.findByQuizIdOrderById(quizId).stream().map(Views::attempt).toList();
    }

    public List<AttemptView> byStudent(long studentId) {
        Access.role(Access.require(accounts, studentId, "Студент"), Role.STUDENT);
        return attempts.findByStudentIdOrderById(studentId).stream().map(Views::attempt).toList();
    }
}
