package ru.ormcourse.platform.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.ormcourse.platform.service.PlatformException;

import java.util.List;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(PlatformException.class)
    ProblemDetail handlePlatform(PlatformException error) {
        return ProblemDetail.forStatusAndDetail(error.status(), error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Проверьте поля запроса.");
        List<String> fields = error.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + " — " + field.getDefaultMessage()).toList();
        problem.setProperty("errors", fields);
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class})
    ProblemDetail handleMalformedInput() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Некорректный формат данных запроса.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleConflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Запись уже существует или операция нарушает связь с другими данными.");
    }
}
