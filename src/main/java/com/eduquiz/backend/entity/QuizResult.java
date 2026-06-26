package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quiz_result")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class QuizResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int quizResultId;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_result_user"))
    private User user;

    @ManyToOne
    @JoinColumn(name = "quiz_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_result_quiz"))
    private Quiz quiz;

    @ManyToOne
    @JoinColumn(name = "personal_statistic_id", foreignKey = @ForeignKey(name = "fk_quiz_result_personal_statistic"))
    private PersonalStatistic personalStatistic;

    @ManyToOne
    @JoinColumn(name = "post_quiz_statistic_id", foreignKey = @ForeignKey(name = "fk_quiz_result_post_quiz_statistic"))
    private PostQuizStatistic postQuizStatistic;

    private double score;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "quiz_result_selected_answer",
            joinColumns = @JoinColumn(name = "quiz_result_id")
    )
    @Column(name = "quiz_answer_id")
    private List<Integer> selectedAnswerIds = new ArrayList<>();

    private Boolean passed;
}
