package ru.ormcourse.platform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.ormcourse.platform.repository.*;
import ru.ormcourse.platform.service.DemoData;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.datasource.url=jdbc:h2:mem:demo;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles({"test", "dev"})
class DemoDataIntegrationTest {
    @Autowired DemoData demo;
    @Autowired ApplicationArguments arguments;
    @Autowired AccountRepository accounts;
    @Autowired CourseRepository courses;
    @Autowired SubmissionRepository submissions;
    @Autowired QuizSubmissionRepository attempts;

    @Test
    void demoStartsWithGradedWorkAndIsIdempotent() throws Exception {
        assertThat(accounts.count()).isEqualTo(3);
        assertThat(courses.count()).isEqualTo(1);
        assertThat(submissions.findAll()).singleElement().satisfies(value -> assertThat(value.getScore()).isEqualTo(9));
        assertThat(attempts.findAll()).singleElement().satisfies(value -> assertThat(value.getScore()).isEqualTo(1));

        demo.run(arguments);

        assertThat(accounts.count()).isEqualTo(3);
        assertThat(courses.count()).isEqualTo(1);
        assertThat(attempts.count()).isEqualTo(1);
    }
}
