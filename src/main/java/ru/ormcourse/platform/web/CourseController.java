package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.CourseInput;
import ru.ormcourse.platform.web.Views.CourseView;
import ru.ormcourse.platform.web.Views.CourseDetails;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CatalogService catalog;

    public CourseController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/courses")
    public List<CourseView> list(@RequestParam(required = false) @Positive Long categoryId) {
        return catalog.listCourses(categoryId);
    }

    @PostMapping("/courses")
    public ResponseEntity<CourseView> create(@Valid @RequestBody CourseInput input) {
        CourseView value = catalog.createCourse(input);
        return Created.at("/courses/" + value.id(), value);
    }

    @GetMapping("/courses/{id}")
    public CourseDetails get(@PathVariable @Positive long id) {
        return catalog.getCourse(id);
    }

    @PutMapping("/courses/{id}")
    public CourseView update(@PathVariable @Positive long id, @Valid @RequestBody CourseInput input) {
        return catalog.updateCourse(id, input);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteCourse(id);
    }
}
