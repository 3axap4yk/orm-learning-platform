package ru.ormcourse.platform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views;
import ru.ormcourse.platform.web.Views.AssignmentView;
import ru.ormcourse.platform.web.Views.SubmissionView;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AssignmentService {
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final AccountRepository accounts;
    private final EnrollmentRepository enrollments;

    public AssignmentService(LessonRepository lessons, AssignmentRepository assignments, SubmissionRepository submissions,
                             AccountRepository accounts, EnrollmentRepository enrollments) {
        this.lessons = lessons;
        this.assignments = assignments;
        this.submissions = submissions;
        this.accounts = accounts;
        this.enrollments = enrollments;
    }

    @Transactional
    public AssignmentView createAssignment(long lessonId, AssignmentInput input) {
        Lesson lesson = Access.require(lessons, lessonId, "Урок");
        Access.teacher(lesson.getModule().getCourse(), input.teacherId());
        Assignment value = new Assignment();
        value.setLesson(lesson);
        applyAssignment(value, input);
        return Views.assignment(assignments.saveAndFlush(value));
    }

    public AssignmentView getAssignment(long id) {
        return Views.assignment(Access.require(assignments, id, "Задание"));
    }

    public List<AssignmentView> listAssignments(long lessonId) {
        Access.require(lessons, lessonId, "Урок");
        return assignments.findByLessonIdOrderById(lessonId).stream().map(Views::assignment).toList();
    }

    @Transactional
    public AssignmentView updateAssignment(long id, AssignmentInput input) {
        Assignment value = lockAssignment(id);
        Access.teacher(value.getLesson().getModule().getCourse(), input.teacherId());
        if (submissions.existsByAssignmentIdAndScoreGreaterThan(id, input.maxScore())) {
            throw PlatformException.conflict("Максимальный балл ниже уже выставленной оценки.");
        }
        applyAssignment(value, input);
        return Views.assignment(value);
    }

    @Transactional
    public void deleteAssignment(long id, long teacherId) {
        Assignment value = lockAssignment(id);
        Access.teacher(value.getLesson().getModule().getCourse(), teacherId);
        assignments.delete(value);
    }

    @Transactional
    public SubmissionView submit(long assignmentId, SubmissionInput input) {
        Assignment assignment = lockAssignment(assignmentId);
        Account student = Access.require(accounts, input.studentId(), "Студент");
        Access.enrolled(enrollments, assignment.getLesson().getModule().getCourse(), student);
        Instant now = Instant.now();
        if (assignment.getDueAt() != null && now.isAfter(assignment.getDueAt())) {
            throw PlatformException.conflict("Срок сдачи задания истёк.");
        }
        if (submissions.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) {
            throw PlatformException.conflict("Решение этого студента уже принято.");
        }
        Submission value = new Submission();
        value.setAssignment(assignment);
        value.setStudent(student);
        value.setSubmittedAt(now);
        value.setContent(input.content());
        return Views.submission(submissions.saveAndFlush(value));
    }

    @Transactional
    public SubmissionView grade(long submissionId, GradeInput input) {
        Submission value = Access.require(submissions, submissionId, "Решение");
        Assignment assignment = lockAssignment(value.getAssignment().getId());
        Access.teacher(assignment.getLesson().getModule().getCourse(), input.teacherId());
        if (input.score() < 0 || input.score() > assignment.getMaxScore()) {
            throw PlatformException.invalid("Балл должен быть в диапазоне от 0 до " + assignment.getMaxScore() + ".");
        }
        value.setScore(input.score());
        value.setFeedback(input.feedback());
        return Views.submission(value);
    }

    public SubmissionView getSubmission(long id) {
        return Views.submission(Access.require(submissions, id, "Решение"));
    }

    public List<SubmissionView> byAssignment(long id) {
        Access.require(assignments, id, "Задание");
        return submissions.findByAssignmentIdOrderById(id).stream().map(Views::submission).toList();
    }

    public List<SubmissionView> byStudent(long id) {
        Access.role(Access.require(accounts, id, "Студент"), Role.STUDENT);
        return submissions.findByStudentIdOrderById(id).stream().map(Views::submission).toList();
    }

    private Assignment lockAssignment(long id) {
        return assignments.findLockedById(id).orElseThrow(() -> PlatformException.missing("Задание", id));
    }

    private void applyAssignment(Assignment value, AssignmentInput input) {
        value.setTitle(input.title());
        value.setDescription(input.description());
        value.setDueAt(input.dueAt());
        value.setMaxScore(input.maxScore());
    }
}
