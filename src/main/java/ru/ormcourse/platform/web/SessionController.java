package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.SessionInput;
import ru.ormcourse.platform.web.Views.SessionView;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SessionController {
    private final CatalogService catalog;

    public SessionController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/courses/{courseId}/sessions")
    public List<SessionView> list(@PathVariable @Positive long courseId) {
        return catalog.listSessions(courseId);
    }

    @PostMapping("/courses/{courseId}/sessions")
    public ResponseEntity<SessionView> create(@PathVariable @Positive long courseId, @Valid @RequestBody SessionInput input) {
        SessionView value = catalog.createSession(courseId, input);
        return Created.at("/sessions/" + value.id(), value);
    }

    @GetMapping("/sessions/{id}")
    public SessionView get(@PathVariable @Positive long id) {
        return catalog.getSession(id);
    }

    @PutMapping("/sessions/{id}")
    public SessionView update(@PathVariable @Positive long id, @Valid @RequestBody SessionInput input) {
        return catalog.updateSession(id, input);
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteSession(id);
    }
}
