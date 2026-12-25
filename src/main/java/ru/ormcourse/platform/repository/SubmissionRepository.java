package ru.ormcourse.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.platform.entity.Submission;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    boolean existsByAssignmentIdAndScoreGreaterThan(Long assignmentId, Integer score);

    List<Submission> findByAssignmentIdOrderById(Long id);

    List<Submission> findByStudentIdOrderById(Long id);
}
