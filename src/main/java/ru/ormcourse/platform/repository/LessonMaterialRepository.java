package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.LessonMaterial;

import java.util.List;

public interface LessonMaterialRepository extends JpaRepository<LessonMaterial, Long> {
    List<LessonMaterial> findByLessonIdOrderById(Long id);
}
