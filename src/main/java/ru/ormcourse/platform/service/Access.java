package ru.ormcourse.platform.service;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.EnrollmentRepository;

final class Access {
    private Access() {}

    static <T> T require(JpaRepository<T, Long> repository, long id, String label) {
        return repository.findById(id).orElseThrow(() -> PlatformException.missing(label, id));
    }

    static void role(Account account, Role role) {
        if (account.getRole() != role) {
            throw PlatformException.forbidden("Для этой операции требуется роль " + role + ".");
        }
    }

    static void teacher(Course course, long teacherId) {
        if (course.getTeacher().getId() != teacherId) {
            throw PlatformException.forbidden("Операция доступна преподавателю этого курса.");
        }
    }

    static void enrolled(EnrollmentRepository enrollments, Course course, Account student) {
        role(student, Role.STUDENT);
        if (enrollments.findByCourseIdAndStudentId(course.getId(), student.getId()).isEmpty()) {
            throw PlatformException.forbidden("Студент должен быть записан на курс.");
        }
    }
}
