package ru.ormcourse.platform.service;

import ru.ormcourse.platform.entity.AnswerOption;
import ru.ormcourse.platform.entity.Question;
import ru.ormcourse.platform.entity.QuestionType;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class QuizScoring {
    private QuizScoring() {}

    static int score(List<Question> questions, Map<Long, Set<Long>> answers) {
        Set<Long> questionIds = questions.stream().map(Question::getId).collect(Collectors.toSet());
        if (!questionIds.containsAll(answers.keySet())) {
            throw PlatformException.invalid("Запрос содержит вопрос из другого теста.");
        }
        int score = 0;
        for (Question question : questions) {
            Set<Long> selected = answers.getOrDefault(question.getId(), Set.of());
            if (question.getType() == QuestionType.SINGLE_CHOICE && selected.size() > 1) {
                throw PlatformException.invalid("В этом вопросе можно выбрать только один вариант.");
            }
            Set<Long> options = question.getOptions().stream().map(AnswerOption::getId).collect(Collectors.toSet());
            if (!options.containsAll(selected)) {
                throw PlatformException.invalid("Выбранный вариант не принадлежит вопросу.");
            }
            Set<Long> correct = question.getOptions().stream().filter(AnswerOption::getCorrect)
                    .map(AnswerOption::getId).collect(Collectors.toSet());
            if (selected.equals(correct)) {
                score++;
            }
        }
        return score;
    }
}
