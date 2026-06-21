package com.eduquiz.backend.repository;
import com.eduquiz.backend.entity.PersonalStatistic;
import com.eduquiz.backend.entity.Quiz;
import com.eduquiz.backend.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizResultRepository extends JpaRepository<QuizResult, Integer> {

    // Ergebnisse für ein bestimmtes Quiz abrufen
    List<QuizResult> findByQuiz(Quiz quiz);
    List<QuizResult> findByPersonalStatistic(PersonalStatistic personalStatistic);

    @Query("SELECT qr FROM QuizResult qr WHERE qr.quiz.quizId = :quizId AND qr.user.userId = :userId")
    Optional<QuizResult> findByQuizIdAndUserId(@Param("quizId") int quizId, @Param("userId") int userId);

    @Modifying
    @Query("DELETE FROM QuizResult qr WHERE qr.quiz.group.groupId = :groupId")
    void deleteByQuizGroupId(@Param("groupId") int groupId);

}

