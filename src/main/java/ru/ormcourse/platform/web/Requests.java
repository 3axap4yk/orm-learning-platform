package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import ru.ormcourse.platform.entity.EnrollmentStatus;
import ru.ormcourse.platform.entity.QuestionType;
import ru.ormcourse.platform.entity.Role;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Requests {
    private Requests() {}

    public record AccountInput(@NotBlank @Size(max = 100) String name,
                               @NotBlank @Email @Size(max = 254) String email,
                               @NotNull Role role) {}
    public record ProfileInput(@NotBlank @Size(max = 2000) String bio, @URL @Size(max = 500) String avatarUrl) {}
    public record NameInput(@NotBlank @Size(max = 100) String name) {}
    public record CourseInput(@NotBlank @Size(max = 160) String title,
                              @NotBlank @Size(max = 4000) String description,
                              @NotNull @Positive Long categoryId, @NotNull @Positive Long teacherId,
                              Set<@NotNull @Positive Long> tagIds) {}
    public record ModuleInput(@NotBlank @Size(max = 160) String title, @NotNull @Positive Integer position) {}
    public record LessonInput(@NotBlank @Size(max = 160) String title, @NotBlank @Size(max = 8000) String content,
                              @NotNull @Positive Integer position) {}
    public record MaterialInput(@NotBlank @Size(max = 160) String title,
                                @NotBlank @URL @Size(max = 500) String url) {}
    public record SessionInput(@NotBlank @Size(max = 160) String title,
                               @NotNull Instant startsAt, @NotNull Instant endsAt) {}
    public record StudentInput(@NotNull @Positive Long studentId) {}
    public record EnrollmentInput(@NotNull EnrollmentStatus status) {}
    public record AssignmentInput(@NotNull @Positive Long teacherId,
                                  @NotBlank @Size(max = 160) String title,
                                  @NotBlank @Size(max = 4000) String description,
                                  Instant dueAt, @NotNull @Positive Integer maxScore) {}
    public record SubmissionInput(@NotNull @Positive Long studentId, @NotBlank @Size(max = 8000) String content) {}
    public record GradeInput(@NotNull @Positive Long teacherId, @NotNull @PositiveOrZero Integer score,
                             @Size(max = 2000) String feedback) {}
    public record QuizInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 160) String title,
                            @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid QuestionInput> questions) {}
    public record QuizTitleInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 160) String title) {}
    public record QuestionInput(@NotBlank @Size(max = 1000) String text, @NotNull QuestionType type,
                                @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid OptionInput> options) {}
    public record OptionInput(@NotBlank @Size(max = 500) String text, @NotNull Boolean correct) {}
    public record AttemptInput(@NotNull @Positive Long studentId,
                               @NotNull Map<@NotNull @Positive Long, @NotNull Set<@NotNull @Positive Long>> answers) {}
    public record ReviewInput(@NotNull @Positive Long studentId, @NotNull @Min(1) @Max(5) Integer rating,
                              @NotBlank @Size(max = 2000) String comment) {}
}
