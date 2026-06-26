package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "quiz")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int quizId;

    private String quizName;

    private String quizDescription;

    private Integer timeLimitMinutes;

    @Enumerated(EnumType.STRING)
    private Visibility visibility;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_group"))
    private Group group;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL)
    private List<QuizQuestion> quizQuestions;

    private Integer passingThreshold;

    public int calculateQuizResult() {

        return 0;
    }

    public enum Visibility {
        PUBLIC, PRIVATE
    }
}
