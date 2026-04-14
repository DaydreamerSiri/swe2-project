package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.PersonalStatistic;
import com.eduquiz.backend.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {

    // Quizzes für eine bestimmte Gruppe abrufen
    List<Quiz> findByGroup_GroupId(int groupId);
}


