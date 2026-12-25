package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.AssignmentService;
import ru.ormcourse.platform.web.Requests.*;
import ru.ormcourse.platform.web.Views.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AssignmentController {
    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @PostMapping("/lessons/{id}/assignments")
    public ResponseEntity<AssignmentView> create(@PathVariable @Positive long id, @Valid @RequestBody AssignmentInput input) {
        AssignmentView value = service.createAssignment(id, input);
        return Created.at("/assignments/" + value.id(), value);
    }

    @GetMapping("/lessons/{id}/assignments")
    public List<AssignmentView> list(@PathVariable @Positive long id) {
        return service.listAssignments(id);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentView get(@PathVariable @Positive long id) {
        return service.getAssignment(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentView update(@PathVariable @Positive long id, @Valid @RequestBody AssignmentInput input) {
        return service.updateAssignment(id, input);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id, @RequestParam @Positive long teacherId) {
        service.deleteAssignment(id, teacherId);
    }

    @PostMapping("/assignments/{id}/submissions")
    public ResponseEntity<SubmissionView> submit(@PathVariable @Positive long id, @Valid @RequestBody SubmissionInput input) {
        SubmissionView value = service.submit(id, input);
        return Created.at("/submissions/" + value.id(), value);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionView> byAssignment(@PathVariable @Positive long id) {
        return service.byAssignment(id);
    }

    @GetMapping("/users/{id}/submissions")
    public List<SubmissionView> byStudent(@PathVariable @Positive long id) {
        return service.byStudent(id);
    }

    @GetMapping("/submissions/{id}")
    public SubmissionView getSubmission(@PathVariable @Positive long id) {
        return service.getSubmission(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable @Positive long id, @Valid @RequestBody GradeInput input) {
        return service.grade(id, input);
    }
}
