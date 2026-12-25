package ru.ormcourse.platform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.ormcourse.platform.entity.*;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.service.CatalogService;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformIntegrationTest {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Autowired CourseRepository courses;
    @Autowired CourseModuleRepository modules;
    @Autowired LessonRepository lessons;
    @Autowired EnrollmentRepository enrollments;
    @Autowired AccountRepository accounts;
    @Autowired TagRepository tags;
    @Autowired CatalogService catalog;

    long teacher;
    long student;
    long category;
    long course;
    int modulePosition;

    @BeforeEach
    void prepareCourse() throws Exception {
        teacher = user("TEACHER");
        student = user("STUDENT");
        category = create("/api/categories", "{\"name\":\"" + UUID.randomUUID() + "\"}");
        course = create("/api/courses", courseInput("JPA"));
    }

    @Test
    void courseCreationPersistsTeacherAndCategory() throws Exception {
        api.perform(get("/api/courses/{id}", course))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course.teacherId").value(teacher))
                .andExpect(jsonPath("$.course.categoryId").value(category))
                .andExpect(jsonPath("$.modules").isEmpty());
    }

    @Test
    void courseUpdatePersistsDescriptionAndTitle() throws Exception {
        api.perform(put("/api/courses/{id}", course).contentType(MediaType.APPLICATION_JSON)
                        .content(courseInput("Новый заголовок")))
                .andExpect(status().isOk());
        assertThat(courses.findById(course).orElseThrow().getTitle()).isEqualTo("Новый заголовок");
    }

    @Test
    void courseDeletionCascadesToModulesLessonsAndEnrollments() throws Exception {
        long module = module();
        long lesson = lesson(module);
        enroll();
        api.perform(delete("/api/courses/{id}", course)).andExpect(status().isNoContent());
        assertThat(courses.existsById(course)).isFalse();
        assertThat(modules.existsById(module)).isFalse();
        assertThat(lessons.existsById(lesson)).isFalse();
        assertThat(enrollments.findByCourseIdAndStudentId(course, student)).isEmpty();
        assertThat(accounts.existsById(student)).isTrue();
    }

    @Test
    void deletingCoursePreservesSharedTags() throws Exception {
        long tag = create("/api/tags", "{\"name\":\"" + UUID.randomUUID() + "\"}");
        String input = courseInput("Связи").replace("}", ",\"tagIds\":[" + tag + "]}");
        long secondCourse = create("/api/courses", input);
        api.perform(get("/api/courses/{id}", secondCourse)).andExpect(jsonPath("$.course.tags[0].id").value(tag));
        api.perform(delete("/api/courses/{id}", secondCourse)).andExpect(status().isNoContent());
        assertThat(tags.existsById(tag)).isTrue();
    }

    @Test
    void lazyCollectionFailsAfterSessionClosesAndDtoWorks() throws Exception {
        long module = module();
        long lesson = lesson(module);
        Course detached = courses.findById(course).orElseThrow();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
        assertThat(catalog.getCourse(course).modules().get(0).lessons().get(0).id()).isEqualTo(lesson);
        api.perform(get("/api/courses/{id}", course))
                .andExpect(jsonPath("$.modules[0].lessons[0].id").value(lesson));
    }

    @Test
    void enrollmentIsUniqueAndVisibleFromBothSides() throws Exception {
        enroll();
        postJson("/api/courses/" + course + "/enrollments", studentInput()).andExpect(status().isConflict());
        api.perform(get("/api/courses/{id}/enrollments", course))
                .andExpect(jsonPath("$[0].studentId").value(student));
        api.perform(get("/api/users/{id}/enrollments", student))
                .andExpect(jsonPath("$[0].courseId").value(course));
    }

    @Test
    void databaseRejectsDuplicateEnrollmentWithoutServiceChecks() throws Exception {
        enroll();
        Enrollment copy = new Enrollment();
        copy.setCourse(courses.getReferenceById(course));
        copy.setStudent(accounts.getReferenceById(student));
        copy.setEnrolledAt(java.time.Instant.now());
        copy.setStatus(EnrollmentStatus.ACTIVE);
        assertThatThrownBy(() -> enrollments.saveAndFlush(copy)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enrollmentCanBeCompletedAndWithdrawn() throws Exception {
        enroll();
        String path = "/api/courses/" + course + "/enrollments/" + student;
        api.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));
        api.perform(delete(path)).andExpect(status().isNoContent());
        api.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    void profileIsUpdatedWithoutCreatingSecondProfile() throws Exception {
        String path = "/api/users/" + student + "/profile";
        JsonNode first = body(api.perform(put(path).contentType(MediaType.APPLICATION_JSON)
                .content("{\"bio\":\"Студент\"}")).andExpect(status().isOk()));
        api.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("{\"bio\":\"Новый текст\"}"))
                .andExpect(jsonPath("$.id").value(first.get("id").asLong()));
        api.perform(get(path)).andExpect(jsonPath("$.bio").value("Новый текст"));
    }

    @Test
    void assignmentIsSubmittedOnceAndGradedByCourseTeacher() throws Exception {
        enroll();
        long assignment = assignment();
        String path = "/api/assignments/" + assignment + "/submissions";
        String answer = "{\"studentId\":" + student + ",\"content\":\"@Entity\"}";
        long submission = create(path, answer);
        postJson(path, answer).andExpect(status().isConflict());
        String grade = "/api/submissions/" + submission + "/grade";
        api.perform(put(grade).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teacherId\":" + teacher + ",\"score\":11}"))
                .andExpect(status().isBadRequest());
        api.perform(put(grade).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teacherId\":" + student + ",\"score\":8}"))
                .andExpect(status().isForbidden());
        api.perform(put(grade).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teacherId\":" + teacher + ",\"score\":8,\"feedback\":\"Хорошо\"}"))
                .andExpect(status().isOk());
        api.perform(get(path)).andExpect(jsonPath("$[0].score").value(8));
        api.perform(get("/api/users/{id}/submissions", student)).andExpect(jsonPath("$[0].feedback").value("Хорошо"));
    }

    @Test
    void studentWithoutEnrollmentCannotSubmit() throws Exception {
        long assignment = assignment();
        postJson("/api/assignments/" + assignment + "/submissions",
                "{\"studentId\":" + student + ",\"content\":\"Ответ\"}").andExpect(status().isForbidden());
    }

    @Test
    void quizSavesScoreAndDoesNotExposeCorrectOptions() throws Exception {
        enroll();
        JsonNode quiz = quiz();
        long id = quiz.get("id").asLong();
        JsonNode question = quiz.get("questions").get(0);
        long questionId = question.get("id").asLong();
        long optionId = question.get("options").get(0).get("id").asLong();
        api.perform(get("/api/quizzes/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
        String route = "/api/quizzes/" + id + "/attempts";
        long attempt = create(route, """
                {"studentId":%d,"answers":{"%d":[%d]}}
                """.formatted(student, questionId, optionId));
        api.perform(get("/api/quiz-attempts/{id}", attempt))
                .andExpect(jsonPath("$.score").value(1)).andExpect(jsonPath("$.maxScore").value(1));
        api.perform(get(route)).andExpect(jsonPath("$[0].studentId").value(student));
        api.perform(get("/api/users/{id}/quiz-attempts", student)).andExpect(jsonPath("$[0].id").value(attempt));
    }

    @Test
    void quizRejectsAnswerFromAnotherQuestion() throws Exception {
        enroll();
        JsonNode first = quiz();
        JsonNode second = quiz();
        long foreignOption = second.get("questions").get(0).get("options").get(0).get("id").asLong();
        long question = first.get("questions").get(0).get("id").asLong();
        postJson("/api/quizzes/" + first.get("id").asLong() + "/attempts", """
                {"studentId":%d,"answers":{"%d":[%d]}}
                """.formatted(student, question, foreignOption)).andExpect(status().isBadRequest());
    }

    @Test
    void indexAndStudentClientAreServed() throws Exception {
        api.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl("index.html"));
        api.perform(get("/platform.js")).andExpect(status().isOk());
    }

    @Test
    void invalidInputAndMissingResourcesReturnStructuredErrors() throws Exception {
        postJson("/api/users", "{\"name\":\"\",\"email\":\"wrong\",\"role\":\"STUDENT\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").isArray());
        api.perform(get("/api/courses/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").isNotEmpty());
    }

    private long user(String role) throws Exception {
        return create("/api/users", """
                {"name":"Пользователь","email":"%s@example.test","role":"%s"}
                """.formatted(UUID.randomUUID(), role));
    }

    private String courseInput(String title) {
        return """
                {"title":"%s","description":"Описание курса","categoryId":%d,"teacherId":%d}
                """.formatted(title, category, teacher);
    }

    private long module() throws Exception {
        int position = ++modulePosition;
        return create("/api/courses/" + course + "/modules",
                "{\"title\":\"Модуль\",\"position\":" + position + "}");
    }

    private long lesson(long module) throws Exception {
        return create("/api/modules/" + module + "/lessons",
                "{\"title\":\"Урок\",\"content\":\"Текст\",\"position\":1}");
    }

    private long assignment() throws Exception {
        return create("/api/lessons/" + lesson(module()) + "/assignments", """
                {"teacherId":%d,"title":"Практика","description":"Опишите сущность","maxScore":10}
                """.formatted(teacher));
    }

    private JsonNode quiz() throws Exception {
        return body(postJson("/api/modules/" + module() + "/quiz", """
                {"teacherId":%d,"title":"Тест","questions":[{"text":"Как объявить ID?",
                "type":"SINGLE_CHOICE","options":[{"text":"@Id","correct":true},{"text":"@Table","correct":false}]}]}
                """.formatted(teacher)).andExpect(status().isCreated()));
    }

    private void enroll() throws Exception {
        create("/api/courses/" + course + "/enrollments", studentInput());
    }

    private String studentInput() {
        return "{\"studentId\":" + student + "}";
    }

    private long create(String path, String input) throws Exception {
        return body(postJson(path, input).andExpect(status().isCreated()).andExpect(header().exists("Location")))
                .get("id").asLong();
    }

    private ResultActions postJson(String path, String input) throws Exception {
        return api.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(input));
    }

    private JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsByteArray());
    }
}
