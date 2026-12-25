package ru.ormcourse.platform.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.platform.service.CatalogService;
import ru.ormcourse.platform.web.Requests.AccountInput;
import ru.ormcourse.platform.web.Views.AccountView;
import ru.ormcourse.platform.web.Requests.ProfileInput;
import ru.ormcourse.platform.web.Views.ProfileView;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final CatalogService catalog;

    public AccountController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/users")
    public List<AccountView> list() {
        return catalog.listAccounts();
    }

    @PostMapping("/users")
    public ResponseEntity<AccountView> create(@Valid @RequestBody AccountInput input) {
        AccountView value = catalog.createAccount(input);
        return Created.at("/users/" + value.id(), value);
    }

    @GetMapping("/users/{id}")
    public AccountView get(@PathVariable @Positive long id) {
        return catalog.getAccount(id);
    }

    @PutMapping("/users/{id}")
    public AccountView update(@PathVariable @Positive long id, @Valid @RequestBody AccountInput input) {
        return catalog.updateAccount(id, input);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        catalog.deleteAccount(id);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileView getProfile(@PathVariable @Positive long id) {
        return catalog.getProfile(id);
    }

    @PutMapping("/users/{id}/profile")
    public ProfileView saveProfile(@PathVariable @Positive long id, @Valid @RequestBody ProfileInput input) {
        return catalog.saveProfile(id, input);
    }

    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable @Positive long id) {
        catalog.deleteProfile(id);
    }
}
