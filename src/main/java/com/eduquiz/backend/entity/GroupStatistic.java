package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "group_statistic")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class GroupStatistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int groupStatisticId;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false, foreignKey = @ForeignKey(name = "fk_group_statistic_group"))
    private Group group;

    @OneToMany(mappedBy = "groupStatistic", cascade = CascadeType.ALL)
    private List<PostQuizStatistic> postQuizStatistics;
}
