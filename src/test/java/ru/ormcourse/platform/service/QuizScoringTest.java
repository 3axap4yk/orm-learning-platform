package ru.ormcourse.platform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.ormcourse.platform.entity.AnswerOption;
import ru.ormcourse.platform.entity.Question;
import ru.ormcourse.platform.entity.QuestionType;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuizScoringTest {
    private List<Question> questions;

    @BeforeEach
    void prepareQuestions() {
        questions = List.of(
                question(1, QuestionType.SINGLE_CHOICE, option(10, true), option(11, false)),
                question(2, QuestionType.MULTIPLE_CHOICE, option(20, true), option(21, true), option(22, false)));
    }

    @Test
    void eachExactAnswerReceivesOnePoint() {
        assertThat(QuizScoring.score(questions, Map.of(1L, Set.of(10L), 2L, Set.of(20L, 21L)))).isEqualTo(2);
    }

    @Test
    void partialMultipleAnswerDoesNotReceiveCredit() {
        assertThat(QuizScoring.score(questions, Map.of(2L, Set.of(20L)))).isZero();
    }

    @Test
    void extraIncorrectOptionDoesNotReceiveCredit() {
        assertThat(QuizScoring.score(questions, Map.of(2L, Set.of(20L, 21L, 22L)))).isZero();
    }

    @Test
    void singleChoiceRejectsMultipleSelections() {
        assertThatThrownBy(() -> QuizScoring.score(questions, Map.of(1L, Set.of(10L, 11L))))
                .isInstanceOf(PlatformException.class);
    }

    @Test
    void missingAnswersReceiveZeroPoints() {
        assertThat(QuizScoring.score(questions, Map.of())).isZero();
    }

    private Question question(long id, QuestionType type, AnswerOption... options) {
        Question value = mock(Question.class);
        when(value.getId()).thenReturn(id);
        when(value.getType()).thenReturn(type);
        when(value.getOptions()).thenReturn(List.of(options));
        return value;
    }

    private AnswerOption option(long id, boolean correct) {
        AnswerOption value = mock(AnswerOption.class);
        when(value.getId()).thenReturn(id);
        when(value.getCorrect()).thenReturn(correct);
        return value;
    }
}
