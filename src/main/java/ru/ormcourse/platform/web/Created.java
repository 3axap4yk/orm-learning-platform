package ru.ormcourse.platform.web;

import org.springframework.http.ResponseEntity;

import java.net.URI;

final class Created {
    private Created() {}

    static <T> ResponseEntity<T> at(String path, T body) {
        return ResponseEntity.created(URI.create("/api" + path)).body(body);
    }
}
