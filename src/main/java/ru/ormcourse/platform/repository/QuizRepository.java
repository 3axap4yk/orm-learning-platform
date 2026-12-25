package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.Quiz;

import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Optional<Quiz> findByModuleId(Long id);
}
