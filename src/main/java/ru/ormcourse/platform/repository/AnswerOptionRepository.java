package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.AnswerOption;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
}
