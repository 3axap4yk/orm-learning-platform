package ru.ormcourse.platform.web;

import ru.ormcourse.platform.entity.*;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public final class Views {
    private Views() {}

    public record AccountView(Long id, String name, String email, Role role) {}
    public record ProfileView(Long id, Long accountId, String bio, String avatarUrl) {}
    public record NameView(Long id, String name) {}
    public record CourseView(Long id, String title, String description, Long categoryId, Long teacherId,
                             List<NameView> tags) {}
    public record CourseDetails(CourseView course, List<ModuleDetails> modules) {}
    public record ModuleView(Long id, Long courseId, String title, int position) {}
    public record ModuleDetails(ModuleView module, List<LessonView> lessons) {}
    public record LessonView(Long id, Long moduleId, String title, String content, int position) {}
    public record MaterialView(Long id, Long lessonId, String title, String url) {}
    public record SessionView(Long id, Long courseId, String title, Instant startsAt, Instant endsAt) {}
    public record EnrollmentView(Long id, Long courseId, String courseTitle, Long studentId, String studentName,
                                 Instant enrolledAt, EnrollmentStatus status) {}
    public record AssignmentView(Long id, Long lessonId, String title, String description, Instant dueAt, int maxScore) {}
    public record SubmissionView(Long id, Long assignmentId, Long studentId, String content,
                                 Instant submittedAt, Integer score, String feedback) {}
    public record QuizView(Long id, Long moduleId, String title, List<QuestionView> questions) {}
    public record QuestionView(Long id, String text, QuestionType type, List<OptionView> options) {}
    public record OptionView(Long id, String text) {}
    public record AttemptView(Long id, Long quizId, Long studentId, int score, int maxScore, Instant takenAt) {}
    public record ReviewView(Long id, Long courseId, Long studentId, int rating, String comment, Instant createdAt) {}

    public static AccountView account(Account value) {
        return new AccountView(value.getId(), value.getName(), value.getEmail(), value.getRole());
    }

    public static ProfileView profile(Profile value) {
        return new ProfileView(value.getId(), value.getAccount().getId(), value.getBio(), value.getAvatarUrl());
    }

    public static NameView category(Category value) {
        return new NameView(value.getId(), value.getName());
    }

    public static NameView tag(Tag value) {
        return new NameView(value.getId(), value.getName());
    }

    public static CourseView course(Course value) {
        List<NameView> tags = value.getTags().stream().map(Views::tag).sorted(Comparator.comparing(NameView::id)).toList();
        return new CourseView(value.getId(), value.getTitle(), value.getDescription(), value.getCategory().getId(),
                value.getTeacher().getId(), tags);
    }

    public static CourseDetails courseDetails(Course value) {
        return new CourseDetails(course(value), value.getModules().stream().map(Views::moduleDetails).toList());
    }

    public static ModuleView module(CourseModule value) {
        return new ModuleView(value.getId(), value.getCourse().getId(), value.getTitle(), value.getPosition());
    }

    public static ModuleDetails moduleDetails(CourseModule value) {
        return new ModuleDetails(module(value), value.getLessons().stream().map(Views::lesson).toList());
    }

    public static LessonView lesson(Lesson value) {
        return new LessonView(value.getId(), value.getModule().getId(), value.getTitle(), value.getContent(),
                value.getPosition());
    }

    public static MaterialView material(LessonMaterial value) {
        return new MaterialView(value.getId(), value.getLesson().getId(), value.getTitle(), value.getUrl());
    }

    public static SessionView session(CourseSession value) {
        return new SessionView(value.getId(), value.getCourse().getId(), value.getTitle(), value.getStartsAt(),
                value.getEndsAt());
    }

    public static EnrollmentView enrollment(Enrollment value) {
        return new EnrollmentView(value.getId(), value.getCourse().getId(), value.getCourse().getTitle(),
                value.getStudent().getId(), value.getStudent().getName(), value.getEnrolledAt(), value.getStatus());
    }

    public static AssignmentView assignment(Assignment value) {
        return new AssignmentView(value.getId(), value.getLesson().getId(), value.getTitle(), value.getDescription(),
                value.getDueAt(), value.getMaxScore());
    }

    public static SubmissionView submission(Submission value) {
        return new SubmissionView(value.getId(), value.getAssignment().getId(), value.getStudent().getId(),
                value.getContent(), value.getSubmittedAt(), value.getScore(), value.getFeedback());
    }

    public static QuizView quiz(Quiz value) {
        return new QuizView(value.getId(), value.getModule().getId(), value.getTitle(),
                value.getQuestions().stream().map(Views::question).toList());
    }

    private static QuestionView question(Question value) {
        return new QuestionView(value.getId(), value.getText(), value.getType(),
                value.getOptions().stream().map(option -> new OptionView(option.getId(), option.getText())).toList());
    }

    public static AttemptView attempt(QuizSubmission value) {
        return new AttemptView(value.getId(), value.getQuiz().getId(), value.getStudent().getId(), value.getScore(),
                value.getMaxScore(), value.getTakenAt());
    }

    public static ReviewView review(CourseReview value) {
        return new ReviewView(value.getId(), value.getCourse().getId(), value.getStudent().getId(), value.getRating(),
                value.getComment(), value.getCreatedAt());
    }
}
