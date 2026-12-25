package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.CourseSession;

import java.util.List;

public interface CourseSessionRepository extends JpaRepository<CourseSession, Long> {
    List<CourseSession> findByCourseIdOrderByStartsAt(Long id);
}
