package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.QuizQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Integer> {

    @EntityGraph(attributePaths = "quizAnswers")
    List<QuizQuestion> findByQuiz_QuizIdOrderByQuizQuestionIdAsc(int quizId);

    @EntityGraph(attributePaths = {"quizAnswers", "quiz"})
    Optional<QuizQuestion> findByQuizQuestionId(int quizQuestionId);
}
