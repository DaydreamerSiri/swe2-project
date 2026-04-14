package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "personal_statistic")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class PersonalStatistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int personalStatisticId;

    @OneToOne(mappedBy = "personalStatistic")
    private User user;

    @OneToMany(mappedBy = "personalStatistic", cascade = CascadeType.ALL)
    private List<QuizResult> quizResults;
}
