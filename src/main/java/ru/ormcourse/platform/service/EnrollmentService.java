package ru.ormcourse.platform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.web.Requests.ReviewInput;
import ru.ormcourse.platform.web.Views;
import ru.ormcourse.platform.web.Views.EnrollmentView;
import ru.ormcourse.platform.web.Views.ReviewView;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final CourseRepository courses;
    private final AccountRepository accounts;
    private final EnrollmentRepository enrollments;
    private final CourseReviewRepository reviews;

    public EnrollmentService(CourseRepository courses, AccountRepository accounts,
                             EnrollmentRepository enrollments, CourseReviewRepository reviews) {
        this.courses = courses;
        this.accounts = accounts;
        this.enrollments = enrollments;
        this.reviews = reviews;
    }

    @Transactional
    public EnrollmentView enroll(long courseId, long studentId) {
        Course course = Access.require(courses, courseId, "Курс");
        Account student = Access.require(accounts, studentId, "Студент");
        Access.role(student, Role.STUDENT);
        if (enrollments.findByCourseIdAndStudentId(courseId, studentId).isPresent()) {
            throw PlatformException.conflict("Студент уже записан на курс.");
        }
        Enrollment value = new Enrollment();
        value.setCourse(course);
        value.setStudent(student);
        value.setStatus(EnrollmentStatus.ACTIVE);
        value.setEnrolledAt(Instant.now());
        return Views.enrollment(enrollments.saveAndFlush(value));
    }

    public EnrollmentView get(long courseId, long studentId) {
        return Views.enrollment(requireEnrollment(courseId, studentId));
    }

    @Transactional
    public EnrollmentView update(long courseId, long studentId, EnrollmentStatus status) {
        Enrollment value = requireEnrollment(courseId, studentId);
        value.setStatus(status);
        return Views.enrollment(value);
    }

    @Transactional
    public void withdraw(long courseId, long studentId) {
        enrollments.delete(requireEnrollment(courseId, studentId));
    }

    public List<EnrollmentView> byCourse(long courseId) {
        Access.require(courses, courseId, "Курс");
        return enrollments.findByCourseIdOrderById(courseId).stream().map(Views::enrollment).toList();
    }

    public List<EnrollmentView> byStudent(long studentId) {
        Access.role(Access.require(accounts, studentId, "Студент"), Role.STUDENT);
        return enrollments.findByStudentIdOrderById(studentId).stream().map(Views::enrollment).toList();
    }

    public List<ReviewView> listReviews(long courseId) {
        Access.require(courses, courseId, "Курс");
        return reviews.findByCourseIdOrderById(courseId).stream().map(Views::review).toList();
    }

    public ReviewView getReview(long id) {
        return Views.review(Access.require(reviews, id, "Отзыв"));
    }

    @Transactional
    public ReviewView createReview(long courseId, ReviewInput input) {
        Course course = Access.require(courses, courseId, "Курс");
        Account student = Access.require(accounts, input.studentId(), "Студент");
        Access.enrolled(enrollments, course, student);
        CourseReview value = new CourseReview();
        value.setCourse(course);
        value.setStudent(student);
        value.setCreatedAt(Instant.now());
        applyReview(value, input);
        return Views.review(reviews.saveAndFlush(value));
    }

    @Transactional
    public ReviewView updateReview(long id, ReviewInput input) {
        CourseReview value = Access.require(reviews, id, "Отзыв");
        if (!value.getStudent().getId().equals(input.studentId())) {
            throw PlatformException.forbidden("Изменить отзыв может его автор.");
        }
        applyReview(value, input);
        return Views.review(value);
    }

    @Transactional
    public void deleteReview(long id) {
        reviews.delete(Access.require(reviews, id, "Отзыв"));
    }

    private Enrollment requireEnrollment(long courseId, long studentId) {
        return enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> PlatformException.missing("Запись на курс для студента", studentId));
    }

    private void applyReview(CourseReview value, ReviewInput input) {
        value.setRating(input.rating());
        value.setComment(input.comment());
    }
}
