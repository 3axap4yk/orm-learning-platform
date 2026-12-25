package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.QuizService;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizController {
    private final QuizService service;

    public QuizController(QuizService service) {
        this.service = service;
    }

    @PostMapping("/modules/{id}/quiz")
    public ResponseEntity<QuizView> create(@PathVariable @Positive long id, @Valid @RequestBody QuizInput input) {
        QuizView value = service.create(id, input);
        return Created.at("/quizzes/" + value.id(), value);
    }

    @GetMapping("/modules/{id}/quiz")
    public QuizView byModule(@PathVariable @Positive long id) {
        return service.getByModule(id);
    }

    @GetMapping("/quizzes/{id}")
    public QuizView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PatchMapping("/quizzes/{id}")
    public QuizView rename(@PathVariable @Positive long id, @Valid @RequestBody QuizTitleInput input) {
        return service.rename(id, input);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id, @RequestParam @Positive long teacherId) {
        service.delete(id, teacherId);
    }

    @PostMapping("/quizzes/{id}/attempts")
    public ResponseEntity<AttemptView> take(@PathVariable @Positive long id, @Valid @RequestBody AttemptInput input) {
        AttemptView value = service.take(id, input);
        return Created.at("/quiz-attempts/" + value.id(), value);
    }

    @GetMapping("/quiz-attempts/{id}")
    public AttemptView getAttempt(@PathVariable @Positive long id) {
        return service.getAttempt(id);
    }

    @GetMapping("/quizzes/{id}/attempts")
    public List<AttemptView> byQuiz(@PathVariable @Positive long id) {
        return service.byQuiz(id);
    }

    @GetMapping("/users/{id}/quiz-attempts")
    public List<AttemptView> byStudent(@PathVariable @Positive long id) {
        return service.byStudent(id);
    }
}
