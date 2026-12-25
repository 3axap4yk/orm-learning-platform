package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.EnrollmentService;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EnrollmentController {
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping("/courses/{id}/enrollments")
    public ResponseEntity<EnrollmentView> enroll(@PathVariable @Positive long id, @Valid @RequestBody StudentInput input) {
        EnrollmentView value = service.enroll(id, input.studentId());
        return Created.at("/courses/" + id + "/enrollments/" + value.studentId(), value);
    }

    @GetMapping("/courses/{id}/enrollments/{studentId}")
    public EnrollmentView get(@PathVariable @Positive long id, @PathVariable @Positive long studentId) {
        return service.get(id, studentId);
    }

    @PutMapping("/courses/{id}/enrollments/{studentId}")
    public EnrollmentView update(@PathVariable @Positive long id, @PathVariable @Positive long studentId,
                                 @Valid @RequestBody EnrollmentInput input) {
        return service.update(id, studentId, input.status());
    }

    @DeleteMapping("/courses/{id}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@PathVariable @Positive long id, @PathVariable @Positive long studentId) {
        service.withdraw(id, studentId);
    }

    @GetMapping("/courses/{id}/enrollments")
    public List<EnrollmentView> byCourse(@PathVariable @Positive long id) {
        return service.byCourse(id);
    }

    @GetMapping("/users/{id}/enrollments")
    public List<EnrollmentView> byStudent(@PathVariable @Positive long id) {
        return service.byStudent(id);
    }

    @PostMapping("/courses/{id}/reviews")
    public ResponseEntity<ReviewView> createReview(@PathVariable @Positive long id, @Valid @RequestBody ReviewInput input) {
        ReviewView value = service.createReview(id, input);
        return Created.at("/reviews/" + value.id(), value);
    }

    @GetMapping("/courses/{id}/reviews")
    public List<ReviewView> listReviews(@PathVariable @Positive long id) {
        return service.listReviews(id);
    }

    @GetMapping("/reviews/{id}")
    public ReviewView getReview(@PathVariable @Positive long id) {
        return service.getReview(id);
    }

    @PutMapping("/reviews/{id}")
    public ReviewView updateReview(@PathVariable @Positive long id, @Valid @RequestBody ReviewInput input) {
        return service.updateReview(id, input);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable @Positive long id) {
        service.deleteReview(id);
    }
}
