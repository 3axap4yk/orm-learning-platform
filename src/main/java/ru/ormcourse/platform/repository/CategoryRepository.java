package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
