package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.NameInput;
import ru.ormcourse.platform.web.Views.NameView;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TagController {
    private final CatalogService catalog;

    public TagController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/tags")
    public List<NameView> list() {
        return catalog.listTags();
    }

    @PostMapping("/tags")
    public ResponseEntity<NameView> create(@Valid @RequestBody NameInput input) {
        NameView value = catalog.createTag(input);
        return Created.at("/tags/" + value.id(), value);
    }

    @GetMapping("/tags/{id}")
    public NameView get(@PathVariable @Positive long id) {
        return catalog.getTag(id);
    }

    @PutMapping("/tags/{id}")
    public NameView update(@PathVariable @Positive long id, @Valid @RequestBody NameInput input) {
        return catalog.updateTag(id, input);
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteTag(id);
    }
}
