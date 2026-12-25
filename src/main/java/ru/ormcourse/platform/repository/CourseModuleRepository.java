package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
}
