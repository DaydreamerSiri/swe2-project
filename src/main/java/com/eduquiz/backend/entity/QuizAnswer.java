package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "quiz_answer")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class QuizAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int quizAnswerId;

    private String answerText;

    private boolean correct;

    @ManyToOne
    @JoinColumn(name = "quiz_question_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_answer_quiz_question"))
    @ToString.Exclude
    private QuizQuestion quizQuestion;

    private boolean userAnswer;
}
