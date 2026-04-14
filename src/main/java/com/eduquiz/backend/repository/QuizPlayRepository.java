package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizPlayRepository extends JpaRepository<QuizResult, Integer> {
    // Custom queries (if needed) can go here
}