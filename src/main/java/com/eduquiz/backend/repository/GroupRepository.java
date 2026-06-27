package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface GroupRepository extends JpaRepository<Group, Integer> {
    Group findByGroupNumberAndGroupPassword(int groupNumber, String groupPassword);

    List<Group> findAllByGroupNumber(int groupNumber);
}
