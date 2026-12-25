package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.MaterialInput;
import ru.ormcourse.platform.web.Views.MaterialView;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MaterialController {
    private final CatalogService catalog;

    public MaterialController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/lessons/{lessonId}/materials")
    public List<MaterialView> list(@PathVariable @Positive long lessonId) {
        return catalog.listMaterials(lessonId);
    }

    @PostMapping("/lessons/{lessonId}/materials")
    public ResponseEntity<MaterialView> create(@PathVariable @Positive long lessonId, @Valid @RequestBody MaterialInput input) {
        MaterialView value = catalog.createMaterial(lessonId, input);
        return Created.at("/materials/" + value.id(), value);
    }

    @GetMapping("/materials/{id}")
    public MaterialView get(@PathVariable @Positive long id) {
        return catalog.getMaterial(id);
    }

    @PutMapping("/materials/{id}")
    public MaterialView update(@PathVariable @Positive long id, @Valid @RequestBody MaterialInput input) {
        return catalog.updateMaterial(id, input);
    }

    @DeleteMapping("/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteMaterial(id);
    }
}
