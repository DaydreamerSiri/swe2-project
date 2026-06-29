package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Integer> {
    Group findByGroupNumberAndGroupPassword(int groupNumber, String groupPassword);

    List<Group> findAllByGroupNumber(int groupNumber);

    @Modifying
    @Query(value = "DELETE FROM user_group WHERE group_id = :groupId", nativeQuery = true)
    void deleteGroupAssignments(@Param("groupId") int groupId);

    @Modifying
    @Query(value = """
            DELETE FROM quiz_answer
            WHERE quiz_question_id IN (
                SELECT quiz_question_id FROM quiz_question
                WHERE quiz_id IN (SELECT quiz_id FROM quiz WHERE group_id = :groupId)
            )
            """, nativeQuery = true)
    void deleteQuizAnswersByGroupId(@Param("groupId") int groupId);

    @Modifying
    @Query(value = """
            DELETE FROM quiz_question
            WHERE quiz_id IN (SELECT quiz_id FROM quiz WHERE group_id = :groupId)
            """, nativeQuery = true)
    void deleteQuizQuestionsByGroupId(@Param("groupId") int groupId);

    @Modifying
    @Query(value = "DELETE FROM quiz WHERE group_id = :groupId", nativeQuery = true)
    void deleteQuizzesByGroupId(@Param("groupId") int groupId);

    @Modifying
    @Query(value = """
            DELETE FROM post_quiz_statistic
            WHERE group_statistic_id IN (
                SELECT group_statistic_id FROM group_statistic WHERE group_id = :groupId
            )
            """, nativeQuery = true)
    void deletePostQuizStatisticsByGroupId(@Param("groupId") int groupId);

    @Modifying
    @Query(value = "DELETE FROM group_statistic WHERE group_id = :groupId", nativeQuery = true)
    void deleteGroupStatisticsByGroupId(@Param("groupId") int groupId);

    @Modifying
    @Query(value = "DELETE FROM groups WHERE group_id = :groupId", nativeQuery = true)
    void deleteGroupById(@Param("groupId") int groupId);
}
