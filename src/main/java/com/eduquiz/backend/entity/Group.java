package com.eduquiz.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "groups")
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int groupId;

    private String groupName;

    private int groupNumber;          // 'gruppennummer'

    private String groupPassword;     // 'gruppenpasswort'

    private String groupDescription;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupStatistic> groupStatistics;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    private List<Quiz> quizzes;

    @ToString.Exclude
    @ManyToMany(mappedBy = "groups")
    private List<User> participants = new ArrayList<>();

}
