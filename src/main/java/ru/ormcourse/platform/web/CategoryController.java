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
public class CategoryController {
    private final CatalogService catalog;

    public CategoryController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/categories")
    public List<NameView> list() {
        return catalog.listCategories();
    }

    @PostMapping("/categories")
    public ResponseEntity<NameView> create(@Valid @RequestBody NameInput input) {
        NameView value = catalog.createCategory(input);
        return Created.at("/categories/" + value.id(), value);
    }

    @GetMapping("/categories/{id}")
    public NameView get(@PathVariable @Positive long id) {
        return catalog.getCategory(id);
    }

    @PutMapping("/categories/{id}")
    public NameView update(@PathVariable @Positive long id, @Valid @RequestBody NameInput input) {
        return catalog.updateCategory(id, input);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteCategory(id);
    }
}
