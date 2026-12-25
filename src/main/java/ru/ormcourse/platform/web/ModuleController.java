package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.ModuleInput;
import ru.ormcourse.platform.web.Views.ModuleView;
import ru.ormcourse.platform.web.Views.ModuleDetails;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ModuleController {
    private final CatalogService catalog;

    public ModuleController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/courses/{courseId}/modules")
    public List<ModuleView> list(@PathVariable @Positive long courseId) {
        return catalog.listModules(courseId);
    }

    @PostMapping("/courses/{courseId}/modules")
    public ResponseEntity<ModuleView> create(@PathVariable @Positive long courseId, @Valid @RequestBody ModuleInput input) {
        ModuleView value = catalog.createModule(courseId, input);
        return Created.at("/modules/" + value.id(), value);
    }

    @GetMapping("/modules/{id}")
    public ModuleDetails get(@PathVariable @Positive long id) {
        return catalog.getModule(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleView update(@PathVariable @Positive long id, @Valid @RequestBody ModuleInput input) {
        return catalog.updateModule(id, input);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteModule(id);
    }
}
