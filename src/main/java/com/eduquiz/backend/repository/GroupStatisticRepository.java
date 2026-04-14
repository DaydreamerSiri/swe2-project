package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.GroupStatistic;
import org.springframework.data.jpa.repository.JpaRepository;



public interface GroupStatisticRepository extends JpaRepository<GroupStatistic, Integer> {
    GroupStatistic findByGroup_GroupId(int groupGroupId);
}
