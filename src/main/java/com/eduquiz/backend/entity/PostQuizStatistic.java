package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "post_quiz_statistic")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class PostQuizStatistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int postQuizStatisticId;

    @OneToMany(mappedBy = "postQuizStatistic", cascade = CascadeType.ALL)
    private List<QuizResult> quizResults;

    @ManyToOne
    @JoinColumn(name = "group_statistic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_post_quiz_statistic_group_statistic"))
    private GroupStatistic groupStatistic;
}
