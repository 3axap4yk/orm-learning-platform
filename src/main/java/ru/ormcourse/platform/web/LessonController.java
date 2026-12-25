package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.LessonInput;
import ru.ormcourse.platform.web.Views.LessonView;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LessonController {
    private final CatalogService catalog;

    public LessonController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/modules/{moduleId}/lessons")
    public List<LessonView> list(@PathVariable @Positive long moduleId) {
        return catalog.listLessons(moduleId);
    }

    @PostMapping("/modules/{moduleId}/lessons")
    public ResponseEntity<LessonView> create(@PathVariable @Positive long moduleId, @Valid @RequestBody LessonInput input) {
        LessonView value = catalog.createLesson(moduleId, input);
        return Created.at("/lessons/" + value.id(), value);
    }

    @GetMapping("/lessons/{id}")
    public LessonView get(@PathVariable @Positive long id) {
        return catalog.getLesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonView update(@PathVariable @Positive long id, @Valid @RequestBody LessonInput input) {
        return catalog.updateLesson(id, input);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteLesson(id);
    }
}
