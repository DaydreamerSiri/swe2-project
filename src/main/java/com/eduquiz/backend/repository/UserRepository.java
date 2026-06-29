package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByName(String name);

    Optional<User> findByNameAndPassword(String name, String password);
    // No DB entry ? Optional.empty : Optional.of(User)

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.groups WHERE u.userId = :id")
    Optional<User> findByIdWithGroups(@Param("id") int id);

    boolean existsByUserIdAndGroups_GroupId(int userId, int groupId);


}
